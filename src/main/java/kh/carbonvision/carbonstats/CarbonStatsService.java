package kh.carbonvision.carbonstats;

import java.util.List;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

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
}