package kh.carbonvision.carbonstats;

import java.util.List;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CarbonStatsService {
    private final CarbonStatsMapper mapper;
    @Transactional(readOnly = true)
    public List<CarbonStats> selectAllMonthlyUsage() {
        return mapper.selectAllMonthlyUsage();
    }
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getMonthlySummary() {
        List<CarbonStats> usageList = mapper.selectAllMonthlyUsage();
        Map<String, Map<String, Object>> summary = new LinkedHashMap<>();
        for (CarbonStats row : usageList) {
            if (row.getUsageAmount() == null) {
                continue;
            }
            String key = row.getUsageYm() + "-" + row.getEnergyTypeNo();
            Map<String, Object> data = summary.computeIfAbsent(key, k -> {
                Map<String, Object> map = new LinkedHashMap<>();
                map.put("usageYm", row.getUsageYm());
                map.put("energyTypeNo", row.getEnergyTypeNo());
                map.put("memberCount", 0);
                map.put("totalUsage", 0.0);
                return map;
            });
            data.put("memberCount",
                    (Integer) data.get("memberCount") + 1);
            data.put("totalUsage",
                    (Double) data.get("totalUsage") + row.getUsageAmount());
        }
        return new ArrayList<>(summary.values());
    }
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getDailySummary() {
        List<CarbonStats> usageList = mapper.selectAllDailyUsage();
        Map<String, Map<String, Object>> summary = new LinkedHashMap<>();
        Set<String> countedMembers = new HashSet<>();
        for (CarbonStats row : usageList) {
            if (row.getUsageAmount() == null
                    || row.getRegDate() == null
                    || row.getUsageYm() == null
                    || row.getMemberNo() == null
                    || row.getEnergyTypeNo() == null) {
                continue;
            }
            String memberKey = row.getMemberNo() + "-"
                    + row.getUsageYm() + "-"
                    + row.getEnergyTypeNo();
            String key = row.getRegDate() + "-"
                    + row.getUsageYm() + "-"
                    + row.getEnergyTypeNo();
            Map<String, Object> data = summary.computeIfAbsent(key, k -> {
                Map<String, Object> map = new LinkedHashMap<>();
                map.put("regDate", row.getRegDate());
                map.put("usageYm", row.getUsageYm());
                map.put("energyTypeNo", row.getEnergyTypeNo());
                map.put("memberCount", 0);
                map.put("totalUsage", 0.0);
                return map;
            });
            if (countedMembers.add(memberKey)) {
                data.put("memberCount",
                        (Integer) data.get("memberCount") + 1);
            }
            data.put("totalUsage",
                    (Double) data.get("totalUsage") + row.getUsageAmount());
        }
        return new ArrayList<>(summary.values());
    }
}