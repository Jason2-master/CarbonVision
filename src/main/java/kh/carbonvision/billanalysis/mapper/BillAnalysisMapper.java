package kh.carbonvision.billanalysis.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;

import kh.carbonvision.billanalysis.dto.BillSaveRequestDto;

@Mapper
public interface BillAnalysisMapper {

    int insertBillAnalysis(BillSaveRequestDto dto);

    int insertFailedBillAnalysis(Map<String, Object> paramMap);

    int insertBillAttachment(Map<String, Object> paramMap);

    List<Map<String, Object>> selectFailedBillSubmissions();
    int updateManualBillAnalysis(Map<String, Object> paramMap);
}