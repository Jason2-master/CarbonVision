package kh.carbonvision.usagestats.model.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kh.carbonvision.usagestats.model.mapper.UsageStatsMapper;
import kh.carbonvision.usagestats.model.vo.UsageStatsVO;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsageStatsService {

    // 월별 전기 기준 사용량
    private static final double[] ELECTRIC_BASELINE = {
            255, 235, 225, 215, 220, 245,
            295, 310, 240, 215, 230, 255
    };

    // 월별 수도 기준 사용량
    private static final double[] WATER_BASELINE = {
            14, 13, 14, 14, 14, 15,
            15, 15, 14, 14, 14, 14
    };

    // 월별 도시가스 기준 사용량
    private static final double[] GAS_BASELINE = {
            92, 82, 62, 38, 20, 13,
            11, 11, 17, 34, 62, 88
    };

    private final UsageStatsMapper usageStatsMapper;

    // 월별 사용량 통계 조회
    @Transactional
    public Map<String, Object> getMonthlyStats(
            Long memberNo, int year) {

        // 기존 미적립 고지서 포인트 확인 및 적립
        saveUsagePointsIfNotExists(memberNo);

        // 월별 사용량 조회
        List<UsageStatsVO> rows =
                usageStatsMapper.selectMonthlyUsageByYear(
                        memberNo, String.valueOf(year)
                );

        // 고지서 적립 포인트 합계
        int billPoint =
                nvl(usageStatsMapper.selectUsagePointSum(memberNo));

        // 챌린지 적립 포인트 합계
        int challengePoint =
                nvl(usageStatsMapper.selectChallengePointSum(memberNo));

        // 전체 포인트 합계
        int totalPoint = billPoint + challengePoint;

        // 월별 사용량 리스트 초기화
        List<Double> electric = emptyYearList();
        List<Double> water = emptyYearList();
        List<Double> gas = emptyYearList();

        // 월별 포인트 리스트 초기화
        Map<String, List<Integer>> monthlyPoints =
                new LinkedHashMap<>();

        for (String key : List.of("electric", "water", "gas")) {

            monthlyPoints.put(
                    key,
                    new ArrayList<>(
                            java.util.Collections.nCopies(12, null)
                    )
            );
        }

        // 월별 사용량 데이터 처리
        if (rows != null) {

            for (UsageStatsVO row : rows) {

                int monthIdx = parseMonthIndex(row.getUsageYm());

                // 잘못된 월 또는 사용량 제외
                if (monthIdx < 0
                        || monthIdx > 11
                        || row.getUsageAmount() == null) {

                    continue;
                }

                // 에너지 종류 확인
                String key = resolveEnergyKey(
                        row.getEnergyTypeNo(),
                        row.getEnergyName()
                );

                // 월별 포인트 저장
                if (monthlyPoints.containsKey(key)) {

                    monthlyPoints.get(key).set(
                            monthIdx,
                            row.getPointAmount()
                    );
                }

                // 전기 사용량 저장
                if ("electric".equals(key)) {

                    electric.set(monthIdx, row.getUsageAmount());

                // 수도 사용량 저장
                } else if ("water".equals(key)) {

                    water.set(monthIdx, row.getUsageAmount());

                // 도시가스 사용량 저장
                } else if ("gas".equals(key)) {

                    gas.set(monthIdx, row.getUsageAmount());
                }
            }
        }

        // 화면에 전달할 결과 생성
        Map<String, Object> result = new LinkedHashMap<>();

        result.put("monthlyPoints", monthlyPoints);
        result.put("year", year);
        result.put("memberNo", memberNo);
        result.put("billPoint", billPoint);
        result.put("challengePoint", challengePoint);
        result.put("totalPoint", totalPoint);
        result.put("electric", electric);
        result.put("water", water);
        result.put("gas", gas);

        return result;
    }

    // 챌린지 성공 포인트 적립
    @Transactional
    public void saveChallengePoint(Long memberNo,
                                   int challengePoint,
                                   String reason) {

        if (memberNo == null || challengePoint <= 0) {
            return;
        }

        String pointReason =
                (reason != null && !reason.isBlank())
                ? reason
                : "챌린지 성공 보상";

        usageStatsMapper.insertChallengePointHistory(
                memberNo,
                challengePoint,
                pointReason
        );
    }

    // [수정] 고지서 분석 완료 후 포인트 즉시 적립
    // 다른 서비스에서도 호출할 수 있도록 public으로 변경
    @Transactional
    public void saveUsagePointsIfNotExists(Long memberNo) {

        // 회원 번호 확인
        if (memberNo == null) {
            throw new IllegalArgumentException("회원 번호가 없습니다.");
        }

        // 동일 회원 동시 적립 방지를 위한 잠금
        usageStatsMapper.lockMember(memberNo);

        // 분석 완료된 고지서 목록 조회
        List<UsageStatsVO> analyses =
                usageStatsMapper.selectCompletedAnalyses(memberNo);

        // 분석 완료 고지서가 없으면 종료
        if (analyses == null || analyses.isEmpty()) {
            return;
        }

        // 고지서별 포인트 계산
        for (UsageStatsVO item : analyses) {

            // 유효하지 않은 고지서 제외
            if (item.getAnalysisNo() == null
                    || item.getUsageAmount() == null) {

                continue;
            }

            // 청구년월에서 월 추출
            int monthIdx = parseMonthIndex(item.getUsageYm());

            // 잘못된 월 제외
            if (monthIdx < 0 || monthIdx > 11) {
                continue;
            }

            // 해당 월의 기준 사용량 조회
            double baseline = getBaseline(
                    item.getEnergyTypeNo(),
                    monthIdx
            );

            // 실제 사용량
            double actual = item.getUsageAmount();

            // 절감률에 따른 포인트 계산
            int point = calculatePoint(baseline, actual);

            // 적립할 포인트가 없으면 제외
            if (point <= 0) {
                continue;
            }

            // 에너지 이름 확인
            String energyLabel =
                    item.getEnergyName() != null
                    ? item.getEnergyName().trim()
                    : "에너지";

            // 고지서 분석번호를 이용한 중복 적립 방지 태그
            String tag =
                    "[고지서#" + item.getAnalysisNo() + "]";

            // 포인트 적립 사유 생성
            String reason =
                    tag + " "
                    + item.getUsageYm() + " "
                    + energyLabel + " 절감 적립";

            // 기존 포인트 적립 여부 확인
            int count =
                    usageStatsMapper.countUsagePointHistory(
                            memberNo,
                            tag
                    );

            // 기존 적립 내역이 없을 때만 포인트 저장
            if (count == 0) {

                usageStatsMapper.insertUsagePointHistory(
                        memberNo,
                        point,
                        reason
                );
            }
        }
    }

    // 절감률에 따른 포인트 계산
    private int calculatePoint(double baseline, double actual) {

        // 기준 사용량 이상이거나 잘못된 사용량이면 0P
        if (baseline <= 0 || actual < 0 || actual >= baseline) {
            return 0;
        }

        // 절감률 계산
        double reductionPercent =
                ((baseline - actual) / baseline) * 100.0;

        // 절감률 소수점 이하 버림
        int wholePercent = (int) Math.floor(reductionPercent);

        // 절감률 1%당 100P 지급
        return Math.max(0, wholePercent * 100);
    }

    // 에너지 종류별 월 기준 사용량 조회
    private double getBaseline(Integer energyTypeNo,
                               int monthIdx) {

        if (energyTypeNo == null
                || monthIdx < 0
                || monthIdx > 11) {

            return 0;
        }

        // 전기
        if (energyTypeNo == 1) {
            return ELECTRIC_BASELINE[monthIdx];
        }

        // 수도
        if (energyTypeNo == 2) {
            return WATER_BASELINE[monthIdx];
        }

        // 도시가스
        if (energyTypeNo == 3) {
            return GAS_BASELINE[monthIdx];
        }

        return 0;
    }

    // NULL 값을 0으로 변환
    private int nvl(Integer value) {

        return value != null ? value : 0;
    }

    // 1월부터 12월까지 빈 리스트 생성
    private List<Double> emptyYearList() {

        List<Double> list = new ArrayList<>(12);

        for (int i = 0; i < 12; i++) {
            list.add(null);
        }

        return list;
    }

    // 청구년월에서 월 인덱스 추출
    private int parseMonthIndex(String usageYm) {

        if (usageYm == null || usageYm.length() < 7) {
            return -1;
        }

        try {

            // 예시 2026-03에서 03 추출
            int month = Integer.parseInt(
                    usageYm.substring(5, 7)
            );

            // 1월은 0번, 12월은 11번 인덱스
            return (month >= 1 && month <= 12)
                    ? month - 1
                    : -1;

        } catch (NumberFormatException e) {

            return -1;
        }
    }

    // 에너지 종류 구분
    private String resolveEnergyKey(Integer energyTypeNo,
                                    String energyName) {

        if (energyTypeNo != null) {

            if (energyTypeNo == 1) {
                return "electric";
            }

            if (energyTypeNo == 2) {
                return "water";
            }

            if (energyTypeNo == 3) {
                return "gas";
            }
        }

        // 에너지 번호가 없는 경우 이름으로 구분
        if (energyName != null) {

            String trimmed = energyName.trim();

            if (trimmed.contains("전기")) {
                return "electric";
            }

            if (trimmed.contains("수도")) {
                return "water";
            }

            if (trimmed.contains("가스")) {
                return "gas";
            }
        }

        return null;
    }
}