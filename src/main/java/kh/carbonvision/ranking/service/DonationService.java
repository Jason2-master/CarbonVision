package kh.carbonvision.ranking.service;

import java.time.Year;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import kh.carbonvision.member.model.vo.Member;
import kh.carbonvision.ranking.mapper.DonationMapper;
import kh.carbonvision.ranking.model.Donation;
import kh.carbonvision.ranking.model.DonationTarget;
import kh.carbonvision.ranking.model.Ranking;

@Service
public class DonationService {

    private static final int FIRST_SEASON = 2025;

    @Autowired
    private RankingService rankingService;

    @Autowired
    private DonationMapper donationMapper;

    /** 지난 시즌 = 나눔 주인공을 뽑는 시즌 (2025년 이전은 없으니 최소 2025) */
    public int prevSeason() {
        return Math.max(FIRST_SEASON, Year.now().getValue() - 1);
    }

    /** 등수별 기부 금액 */
    public static int amountFor(int rank) {
        if (rank == 1) {
            return 50000;
        }
        if (rank == 2) {
            return 30000;
        }
        return 20000;
    }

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

    // ---------- 저장 (서버에서 1~3등인지 다시 확인) ----------

    /** 기부처 선택. 성공하면 null, 실패하면 이유를 돌려줌 */
    public String choose(int memberNo, int targetNo) {
        int rank = myRank(memberNo);
        if (rank < 1 || rank > 3) {
            return "나눔 주인공만 기부처를 고를 수 있어요.";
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
            return "이미 마감되어 바꿀 수 없어요.";
        }
        return null;
    }

    /** 닉네임 공개 동의 저장. 성공하면 null */
    public String consent(int memberNo, String consentYn, String promoYn) {
        int rank = myRank(memberNo);
        if (rank < 1 || rank > 3) {
            return "나눔 주인공만 동의할 수 있어요.";
        }
        if (!"Y".equals(consentYn) && !"N".equals(consentYn)) {
            return "동의 값이 올바르지 않아요.";
        }
        String promo = "Y".equals(promoYn) ? "Y" : "N";
        ensureRow(memberNo, rank);
        if (donationMapper.updateConsent(memberNo, prevSeason(), consentYn, promo) == 0) {
            return "이미 마감되어 바꿀 수 없어요.";
        }
        return null;
    }

    /** 동의 답 지우기(답 바꾸기). 성공하면 null */
    public String resetConsent(int memberNo) {
        int rank = myRank(memberNo);
        if (rank < 1 || rank > 3) {
            return "나눔 주인공만 바꿀 수 있어요.";
        }
        donationMapper.resetConsent(memberNo, prevSeason());
        return null;
    }

    private void ensureRow(int memberNo, int rank) {
        try {
            donationMapper.insertDonationIfAbsent(memberNo, prevSeason(), rank, amountFor(rank));
        } catch (DuplicateKeyException e) {
            // 동시에 눌러서 이미 만들어진 경우: 그대로 사용
        }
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

        StringBuilder sb = new StringBuilder();
        sb.append("{\"season\":").append(season);
        sb.append(",\"myNo\":").append(Math.max(memberNo, 0));
        sb.append(",\"myRank\":").append(myRank(memberNo));

        sb.append(",\"targets\":[");
        boolean first = true;
        for (DonationTarget t : donationMapper.selectTargetList()) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            sb.append("{\"no\":").append(t.getTargetNo());
            sb.append(",\"type\":").append(quote(t.getDisasterType()));
            sb.append(",\"region\":").append(quote(t.getRegion()));
            sb.append('}');
        }

        sb.append("],\"winners\":[");
        first = true;
        for (Ranking r : winners()) {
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