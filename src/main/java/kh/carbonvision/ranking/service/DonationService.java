package kh.carbonvision.ranking.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import kh.carbonvision.member.model.vo.Member;
import kh.carbonvision.ranking.mapper.DonationMapper;
import kh.carbonvision.ranking.model.Donation;
import kh.carbonvision.ranking.model.DonationHistory;
import kh.carbonvision.ranking.model.DonationTarget;
import kh.carbonvision.ranking.model.Ranking;

@Service
public class DonationService {

    private static final int FIRST_SEASON = 2025;
    /** 선택·동의 가능 기간: 1월 1일 ~ 1월 31일 (2월 1일부터 막힘) */
    private static final int OPEN_END_MONTH = 1;
    private static final int OPEN_END_DAY = 31;

    /** 시험용: application.properties 에 donation.today=2027-01-10 처럼 쓰면 그 날짜로 계산 (비워두면 오늘) */
    @Value("${donation.today:}")
    private String todayOverride;

    @Autowired
    private RankingService rankingService;

    @Autowired
    private DonationMapper donationMapper;

    // ---------- 날짜 규칙 ----------

    public LocalDate today() {
        if (todayOverride != null && !todayOverride.isBlank()) {
            return LocalDate.parse(todayOverride.trim());
        }
        return LocalDate.now();
    }

    /** 지난 시즌 = 나눔 주인공을 뽑는 시즌 (2025년 이전은 없으니 최소 2025) */
    public int prevSeason() {
        return Math.max(FIRST_SEASON, today().getYear() - 1);
    }

    /** 선택 시작일: 시즌 다음 해 1월 1일 */
    public LocalDate openFrom() {
        return LocalDate.of(prevSeason() + 1, 1, 1);
    }

    /** 선택 마감일: 시즌 다음 해 1월 31일 (이 날까지 가능) */
    public LocalDate deadline() {
        return LocalDate.of(prevSeason() + 1, OPEN_END_MONTH, OPEN_END_DAY);
    }

    /** 지금 기부처 선택·동의가 가능한가 */
    public boolean isOpen() {
        LocalDate t = today();
        return !t.isBefore(openFrom()) && !t.isAfter(deadline());
    }

    private String deadlineText() {
        return deadline().getMonthValue() + "월 " + deadline().getDayOfMonth() + "일";
    }

    private String closedMessage() {
        return "선택 기간(" + openFrom().getMonthValue() + "월 " + openFrom().getDayOfMonth() + "일~"
                + deadlineText() + ")이 끝나서 바꿀 수 없어요.";
    }

    /** 기부 금액 = 그 시즌 포인트 (1포인트 = 1원) */
    private int amountOf(int memberNo) {
        for (Ranking r : winners()) {
            if (r.getMemberNo() == memberNo) {
                return r.getTotalPoint();
            }
        }
        return 0;
    }

    // ---------- 주인공 ----------

    /** 지난 시즌 랭킹 1~3위 (포인트 0점은 제외) */
    public List<Ranking> winners() {
        List<Ranking> result = new ArrayList<>();
        for (Ranking r : rankingService.selectRankingList("SEASON", prevSeason())) {
            if (r.getRanking() <= 3 && r.getTotalPoint() > 0) {
                result.add(r);
            }
        }
        return result;
    }

    /** 내 지난 시즌 등수 (1~3등이 아니거나 비로그인이면 0) */
    public int myRank(int memberNo) {
        if (memberNo <= 0) {
            return 0;
        }
        for (Ranking r : winners()) {
            if (r.getMemberNo() == memberNo) {
                return r.getRanking();
            }
        }
        return 0;
    }

    private Donation findMine(int memberNo) {
        for (Donation d : donationMapper.selectDonationList(prevSeason())) {
            if (d.getMemberNo() == memberNo) {
                return d;
            }
        }
        return null;
    }

    // ---------- 주인공 저장 (서버에서 1~3등·기간을 다시 확인) ----------

    /** 기부처 선택. 성공하면 null, 실패하면 이유를 돌려줌 */
    public String choose(int memberNo, int targetNo) {
        int rank = myRank(memberNo);
        if (rank < 1 || rank > 3) {
            return "나눔 주인공만 기부처를 고를 수 있어요.";
        }
        if (!isOpen()) {
            return closedMessage();
        }
        boolean exists = false;
        for (DonationTarget t : donationMapper.selectTargetList()) {
            if (t.getTargetNo() == targetNo) {
                exists = true;
            }
        }
        if (!exists) {
            return "없는 기부처예요.";
        }
        ensureRow(memberNo, rank);
        if (donationMapper.updateTarget(memberNo, prevSeason(), targetNo) == 0) {
            return "이미 확정되어 바꿀 수 없어요.";
        }
        return null;
    }

    /** 닉네임 공개 동의 저장. 성공하면 null. 마감 뒤에는 '동의 철회(N)'만 가능 */
    public String consent(int memberNo, String consentYn, String promoYn) {
        int rank = myRank(memberNo);
        if (rank < 1 || rank > 3) {
            return "나눔 주인공만 동의할 수 있어요.";
        }
        if (!"Y".equals(consentYn) && !"N".equals(consentYn)) {
            return "동의 값이 올바르지 않아요.";
        }
        if (!isOpen()) {
            Donation mine = findMine(memberNo);
            if ("N".equals(consentYn) && mine != null && "Y".equals(mine.getConsentYn())) {
                donationMapper.withdrawConsent(memberNo, prevSeason());
                return null;
            }
            return closedMessage();
        }
        String promo = "Y".equals(promoYn) ? "Y" : "N";
        ensureRow(memberNo, rank);
        if (donationMapper.updateConsent(memberNo, prevSeason(), consentYn, promo) == 0) {
            return "이미 확정되어 바꿀 수 없어요.";
        }
        return null;
    }

    /** 동의 답 지우기(답 바꾸기). 성공하면 null */
    public String resetConsent(int memberNo) {
        int rank = myRank(memberNo);
        if (rank < 1 || rank > 3) {
            return "나눔 주인공만 바꿀 수 있어요.";
        }
        if (!isOpen()) {
            return closedMessage();
        }
        donationMapper.resetConsent(memberNo, prevSeason());
        return null;
    }

    /** 기록이 없으면 만들기. 익명으로 기부해도 DB에 기록이 남도록 */
    private void ensureRow(int memberNo, int rank) {
        try {
            donationMapper.insertDonationIfAbsent(memberNo, prevSeason(), rank, amountOf(memberNo));
        } catch (DuplicateKeyException e) {
            // 동시에 눌러서 이미 만들어진 경우: 그대로 사용
        }
    }

    // ---------- 관리자: 기부 확정 ----------

    /** 관리자 화면에 보여줄 주인공별 한 줄 */
    public List<Map<String, Object>> adminRows() {
        Map<Integer, Donation> saved = new HashMap<>();
        for (Donation d : donationMapper.selectDonationList(prevSeason())) {
            saved.put(d.getMemberNo(), d);
        }
        Map<Integer, String> targetName = new HashMap<>();
        for (DonationTarget t : donationMapper.selectTargetList()) {
            targetName.put(t.getTargetNo(), t.getTargetName());
        }
        List<Ranking> winners = winners();

        // 가장 많이 고른 기부처 (못 고른 사람의 기본 입력값으로 씀)
        Map<Integer, Integer> cnt = new LinkedHashMap<>();
        for (Ranking r : winners) {
            Donation d = saved.get(r.getMemberNo());
            if (d != null && d.getTargetNo() != null) {
                cnt.merge(d.getTargetNo(), 1, Integer::sum);
            }
        }
        Integer best = null;
        for (Map.Entry<Integer, Integer> e : cnt.entrySet()) {
            if (best == null || e.getValue() > cnt.get(best)) {
                best = e.getKey();
            }
        }
        String majority = best == null ? "" : targetName.get(best);

        List<Map<String, Object>> rows = new ArrayList<>();
        for (Ranking r : winners) {
            Donation d = saved.get(r.getMemberNo());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("memberNo", r.getMemberNo());
            row.put("rank", r.getRanking());
            row.put("nick", r.getNickname());
            String consent = d == null ? null : d.getConsentYn();
            row.put("consent", "Y".equals(consent) ? "닉네임 공개 동의" : ("N".equals(consent) ? "동의 안 함(익명)" : "답 없음(익명)"));
            String chosen = d == null || d.getTargetNo() == null ? "" : targetName.get(d.getTargetNo());
            row.put("chosen", chosen);
            row.put("amount", d == null ? r.getTotalPoint() : d.getDonationAmount());
            boolean done = d != null && "DONE".equals(d.getDonationStatus());
            row.put("done", done);
            row.put("donatedName", done ? d.getDonatedName() : "");
            row.put("suggest", !chosen.isEmpty() ? chosen : majority);
            rows.add(row);
        }
        return rows;
    }

    /** 선택 기간이 끝난 뒤에만 확정 가능 */
    public boolean canConfirm() {
        return today().isAfter(deadline());
    }

    /**
     * 기부 확정: 모든 주인공의 기록을 만들고(익명 포함), 입력한 기부처명으로 DONE 처리.
     * 성공하면 null, 실패하면 이유
     */
    public String confirm(List<Integer> memberNos, List<String> names) {
        if (!canConfirm()) {
            return "선택 기간(" + deadlineText() + "까지)이 끝난 뒤에 확정할 수 있어요.";
        }
        int season = prevSeason();
        Map<Integer, Integer> rankOf = new HashMap<>();
        for (Ranking r : winners()) {
            rankOf.put(r.getMemberNo(), r.getRanking());
            ensureRow(r.getMemberNo(), r.getRanking());
        }
        for (int i = 0; i < memberNos.size() && i < names.size(); i++) {
            Integer memberNo = memberNos.get(i);
            String name = names.get(i) == null ? "" : names.get(i).trim();
            if (!rankOf.containsKey(memberNo) || name.isEmpty()) {
                continue;
            }
            if (name.length() > 100) {
                return "기부처명은 100자까지 쓸 수 있어요.";
            }
            donationMapper.confirmDonation(memberNo, season, name);
        }
        return null;
    }

    /** 확정한 기부처명 고치기 (관리자 화면에 보이는 시즌). 성공하면 null, 실패하면 이유 */
    public String updateDonatedName(int memberNo, String name) {
        String donatedName = name == null ? "" : name.trim();
        if (donatedName.isEmpty()) {
            return "기부처명을 입력해 주세요.";
        }
        if (donatedName.length() > 100) {
            return "기부처명은 100자까지 쓸 수 있어요.";
        }
        if (donationMapper.updateDonatedName(memberNo, prevSeason(), donatedName) == 0) {
            return "확정된 기부만 수정할 수 있어요.";
        }
        return null;
    }

    // ---------- 화면에 넘길 데이터(JSON) ----------

    public String seedJsonFor(Member loginUser) {
        return seedJson(loginUser == null ? 0 : loginUser.getMemberNo());
    }

    public String seedJson(int memberNo) {
        int season = prevSeason();
        Map<Integer, Donation> saved = new HashMap<>();
        for (Donation d : donationMapper.selectDonationList(season)) {
            saved.put(d.getMemberNo(), d);
        }
        List<Ranking> winners = winners();

        boolean confirmed = !winners.isEmpty();
        for (Ranking r : winners) {
            Donation d = saved.get(r.getMemberNo());
            if (d == null || !"DONE".equals(d.getDonationStatus())) {
                confirmed = false;
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("{\"season\":").append(season);
        sb.append(",\"myNo\":").append(Math.max(memberNo, 0));
        sb.append(",\"myRank\":").append(myRank(memberNo));
        sb.append(",\"open\":").append(isOpen());
        sb.append(",\"confirmed\":").append(confirmed);
        sb.append(",\"deadline\":").append(quote(deadlineText()));

        sb.append(",\"targets\":[");
        boolean first = true;
        for (DonationTarget t : donationMapper.selectTargetList()) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            sb.append("{\"no\":").append(t.getTargetNo());
            sb.append(",\"type\":").append(quote(t.getDisasterType()));
            sb.append('}');
        }

        sb.append("],\"winners\":[");
        first = true;
        for (Ranking r : winners) {
            Donation d = saved.get(r.getMemberNo());
            boolean me = r.getMemberNo() == memberNo;
            String consent = d == null ? null : d.getConsentYn();
            // 닉네임은 본인이거나 공개에 동의한 경우에만 내려보냄
            String nick = (me || "Y".equals(consent)) ? r.getNickname() : "";
            if (!first) {
                sb.append(',');
            }
            first = false;
            sb.append("{\"rank\":").append(r.getRanking());
            sb.append(",\"me\":").append(me);
            sb.append(",\"nick\":").append(quote(nick));
            sb.append(",\"targetNo\":").append(d == null || d.getTargetNo() == null ? "null" : d.getTargetNo().toString());
            sb.append(",\"consent\":").append(quote(consent));
            sb.append(",\"promo\":").append(quote(d == null ? null : d.getPromoYn()));
            sb.append(",\"status\":").append(quote(d == null ? "PENDING" : d.getDonationStatus()));
            sb.append(",\"amount\":").append(d == null ? r.getTotalPoint() : d.getDonationAmount());
            sb.append('}');
        }

        // 기부 확정된 내역 (관리자가 입력한 기부처명 기준)
        sb.append("],\"history\":[");
        first = true;
        for (DonationHistory h : donationMapper.selectHistoryList()) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            sb.append("{\"year\":").append(h.getSeason());
            sb.append(",\"rank\":").append(h.getRanking());
            sb.append(",\"nick\":").append(quote("Y".equals(h.getConsentYn()) ? h.getNickname() : ""));
            sb.append(",\"name\":").append(quote(h.getDonatedName()));
            sb.append(",\"amount\":").append(h.getDonationAmount());
            sb.append('}');
        }
        sb.append("]}");
        return sb.toString();
    }

    private static String quote(String s) {
        if (s == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '<': sb.append("\\u003c"); break;
                case '>': sb.append("\\u003e"); break;
                case '&': sb.append("\\u0026"); break;
                case '\u2028': sb.append("\\u2028"); break;
                case '\u2029': sb.append("\\u2029"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.append('"').toString();
    }
}