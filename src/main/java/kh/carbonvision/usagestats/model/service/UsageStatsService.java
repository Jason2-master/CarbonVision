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

    private static final double[] ELECTRIC_BASELINE = {255, 235, 225, 215, 220, 245, 295, 310, 240, 215, 230, 255};
    private static final double[] WATER_BASELINE    = {14, 13, 14, 14, 14, 15, 15, 15, 14, 14, 14, 14};
    private static final double[] GAS_BASELINE      = {92, 82, 62, 38, 20, 13, 11, 11, 17, 34, 62, 88};

    private final UsageStatsMapper usageStatsMapper;

    @Transactional
    public Map<String, Object> getMonthlyStats(Long memberNo, int year) {
        // 1. 고지서 사용량이 기준 사용량보다 낮으면 1%당 100P 계산 후 POINT_HISTORY.POINT_AMOUNT에 저장
        usageStatsMapper.lockMember(memberNo);
        saveUsagePointsIfNotExists(memberNo);

        // 2. 월별 사용량 및 사용량/챌린지 포인트 합산 조회
        List<UsageStatsVO> rows = usageStatsMapper.selectMonthlyUsageByYear(memberNo, String.valueOf(year));
        int billPoint = nvl(usageStatsMapper.selectUsagePointSum(memberNo));
        int challengePoint = nvl(usageStatsMapper.selectChallengePointSum(memberNo));
        int totalPoint = billPoint + challengePoint;

        List<Double> electric = emptyYearList();
        List<Double> water = emptyYearList();
        List<Double> gas = emptyYearList();

        Map<String, List<Integer>> monthlyPoints = new LinkedHashMap<>();
        for (String key : List.of("electric", "water", "gas")) {
            monthlyPoints.put(key, new ArrayList<>(java.util.Collections.nCopies(12, null)));
        }

        if (rows != null) {
            for (UsageStatsVO row : rows) {
                int monthIdx = parseMonthIndex(row.getUsageYm());
                if (monthIdx < 0 || monthIdx > 11 || row.getUsageAmount() == null) {
                    continue;
                }

                String key = resolveEnergyKey(row.getEnergyTypeNo(), row.getEnergyName());
                if (monthlyPoints.containsKey(key)) monthlyPoints.get(key).set(monthIdx, row.getPointAmount());
                if ("electric".equals(key)) {
                    electric.set(monthIdx, row.getUsageAmount());
                } else if ("water".equals(key)) {
                    water.set(monthIdx, row.getUsageAmount());
                } else if ("gas".equals(key)) {
                    gas.set(monthIdx, row.getUsageAmount());
                }
            }
        }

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

    @Transactional
    public void saveChallengePoint(Long memberNo, int challengePoint, String reason) {
        if (memberNo == null || challengePoint <= 0) {
            return;
        }
        String pointReason = (reason != null && !reason.isBlank()) ? reason : "챌린지 성공 보상";
        usageStatsMapper.insertChallengePointHistory(memberNo, challengePoint, pointReason);
    }

    private void saveUsagePointsIfNotExists(Long memberNo) {
        List<UsageStatsVO> analyses = usageStatsMapper.selectCompletedAnalyses(memberNo);
        if (analyses == null || analyses.isEmpty()) {
            return;
        }

        for (UsageStatsVO item : analyses) {
            int monthIdx = parseMonthIndex(item.getUsageYm());
            double baseline = getBaseline(item.getEnergyTypeNo(), monthIdx);
            double actual = item.getUsageAmount() != null ? item.getUsageAmount() : baseline;

            // 실제 사용량이 기준 사용량보다 낮을 때만 1%당 100P 계산
            int point = calculatePoint(baseline, actual);
            if (point <= 0) {
                continue;
            }

            String energyLabel = item.getEnergyName() != null ? item.getEnergyName().trim() : "에너지";
            String reason = "[고지서#" + item.getAnalysisNo() + "] " + item.getUsageYm() + " " + energyLabel + " 절감 적립";

            if (usageStatsMapper.countUsagePointHistory(memberNo, "[고지서#" + item.getAnalysisNo() + "]") == 0) {
                usageStatsMapper.insertUsagePointHistory(memberNo, point, reason);
            }
        }
    }

    private int calculatePoint(double baseline, double actual) {
        if (baseline <= 0 || actual >= baseline) {
            return 0;
        }
        double reductionPercent = ((baseline - actual) / baseline) * 100.0;
        int wholePercent = (int) Math.floor(reductionPercent);
        return Math.max(0, wholePercent * 100);
    }

    private double getBaseline(Integer energyTypeNo, int monthIdx) {
        if (energyTypeNo == null || monthIdx < 0 || monthIdx > 11) {
            return 0;
        }
        if (energyTypeNo == 1) return ELECTRIC_BASELINE[monthIdx];
        if (energyTypeNo == 2) return WATER_BASELINE[monthIdx];
        if (energyTypeNo == 3) return GAS_BASELINE[monthIdx];
        return 0;
    }

    private int nvl(Integer value) {
        return value != null ? value : 0;
    }

    private List<Double> emptyYearList() {
        List<Double> list = new ArrayList<>(12);
        for (int i = 0; i < 12; i++) {
            list.add(null);
        }
        return list;
    }

    private int parseMonthIndex(String usageYm) {
        if (usageYm == null || usageYm.length() < 7) {
            return -1;
        }
        try {
            int month = Integer.parseInt(usageYm.substring(5, 7));
            return (month >= 1 && month <= 12) ? month - 1 : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private String resolveEnergyKey(Integer energyTypeNo, String energyName) {
        if (energyTypeNo != null) {
            if (energyTypeNo == 1) return "electric";
            if (energyTypeNo == 2) return "water";
            if (energyTypeNo == 3) return "gas";
        }
        if (energyName != null) {
            String trimmed = energyName.trim();
            if (trimmed.contains("전기")) return "electric";
            if (trimmed.contains("수도")) return "water";
            if (trimmed.contains("가스")) return "gas";
        }
        return null;
    }
}