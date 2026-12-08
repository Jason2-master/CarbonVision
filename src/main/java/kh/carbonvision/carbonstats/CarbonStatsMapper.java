package kh.carbonvision.carbonstats;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CarbonStatsMapper {
    List<CarbonStats> selectAllMonthlyUsage();
    List<CarbonStats> selectAllDailyUsage();
}