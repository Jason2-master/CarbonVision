package kh.carbonvision.rsbp.mapper;

import org.apache.ibatis.annotations.Mapper;
import kh.carbonvision.rsbp.dto.HomeHygrometerDto;

@Mapper
public interface HomeHygrometerMapper {
    void insertMeasurement(HomeHygrometerDto dto);
    int deleteOldMeasurements();
}