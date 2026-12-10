package kh.carbonvision.rsbp.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import kh.carbonvision.rsbp.dto.HomeHygrometerDto;

@Mapper
public interface HomeHygrometerMapper {
    void insertMeasurement(HomeHygrometerDto dto);
    int deleteOldMeasurements();

    HomeHygrometerDto selectLatestMeasurement(@Param("memberNo") Long memberNo);
}