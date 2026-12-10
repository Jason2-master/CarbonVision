package kh.carbonvision.rsbp.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import kh.carbonvision.rsbp.dto.HomeHygrometerDto;

@Mapper
public interface HomeHygrometerMapper {
    void insertMeasurement(HomeHygrometerDto dto);
    int deleteOldMeasurements();

    HomeHygrometerDto selectLatestMeasurement(@Param("memberNo") Long memberNo);
    
    // 하루 추이 (00~23시)
    List<HomeHygrometerDto> selectDailyTrend(@Param("memberNo") Long memberNo);

    // 일주일 추이 (최근 7일 × 4파트 = 최대 28구간)
    List<HomeHygrometerDto> selectWeeklyTrend(@Param("memberNo") Long memberNo);
}