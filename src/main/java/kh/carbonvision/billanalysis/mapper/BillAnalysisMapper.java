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
    
    Integer lockMember(Integer memberNo);

    int clearPreviousAwards(Map<String, Object> paramMap);

    int supersedePreviousBills(Map<String, Object> paramMap);

    int updateManualBillAnalysis(Map<String, Object> paramMap);

    Long selectPointHistoryNoByAnalysis(Map<String, Object> paramMap);

    int updatePointHistoryAmount(Map<String, Object> paramMap);

    int insertPointHistory(Map<String, Object> paramMap);

    int updateRejectBillAnalysis(Map<String, Object> paramMap);

    List<Map<String, Object>> selectMemberBillHistory(Integer memberNo);
}