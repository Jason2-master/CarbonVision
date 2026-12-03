package kh.carbonvision.billanalysis.mapper;

import kh.carbonvision.billanalysis.dto.BillSaveRequestDto;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BillAnalysisMapper {
    int insertBillAnalysis(BillSaveRequestDto dto);
}