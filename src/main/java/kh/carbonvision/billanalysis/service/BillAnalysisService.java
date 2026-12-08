package kh.carbonvision.billanalysis.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kh.carbonvision.billanalysis.dto.BillSaveRequestDto;
import kh.carbonvision.billanalysis.mapper.BillAnalysisMapper;

@Service
public class BillAnalysisService {

    private final BillAnalysisMapper billAnalysisMapper;

    public BillAnalysisService(BillAnalysisMapper billAnalysisMapper) {
        this.billAnalysisMapper = billAnalysisMapper;
    }

    @Transactional
    public void saveBillAnalysis(BillSaveRequestDto dto) {
        if (dto.getMemberNo() == null) {
            dto.setMemberNo(2);
        }
        if (dto.getEnergyTypeNo() == null || dto.getUsageYm() == null || dto.getUsageAmount() == null) {
            throw new IllegalArgumentException("필수 분석 항목(에너지 유형, 사용년월, 사용량)이 누락되었습니다.");
        }

        int inserted = billAnalysisMapper.insertBillAnalysis(dto);
        if (inserted <= 0) {
            throw new RuntimeException("BILL_ANALYSIS 테이블 저장에 실패했습니다.");
        }
    }

    @Transactional
    public void saveFailedBill(Integer memberNo,
                               String usageYm,
                               Integer energyTypeNo,
                               String originalName,
                               String changeName,
                               String filePath) {
        Map<String, Object> billParam = new HashMap<>();
        billParam.put("memberNo", memberNo);
        billParam.put("usageYm", usageYm);
        billParam.put("energyTypeNo", energyTypeNo);

        int insertedBill = billAnalysisMapper.insertFailedBillAnalysis(billParam);
        if (insertedBill <= 0 || billParam.get("analysisNo") == null) {
            throw new RuntimeException("실패 고지서 BILL_ANALYSIS 저장에 실패했습니다.");
        }

        Map<String, Object> attachParam = new HashMap<>();
        attachParam.put("refNo", billParam.get("analysisNo"));
        attachParam.put("originalName", originalName);
        attachParam.put("changeName", changeName);
        attachParam.put("filePath", filePath);

        int insertedAttach = billAnalysisMapper.insertBillAttachment(attachParam);
        if (insertedAttach <= 0) {
            throw new RuntimeException("고지서 ATTACHMENT 저장에 실패했습니다.");
        }
    }

    public List<Map<String, Object>> getFailedBillSubmissions() {
        List<Map<String, Object>> list = billAnalysisMapper.selectFailedBillSubmissions();
        for (Map<String, Object> row : list) {
            Object changeName = row.get("changeName");
            if (changeName != null && !changeName.toString().isBlank()) {
                row.put("imageUrl", "/bill-analysis/" + changeName.toString());
            } else {
                row.put("imageUrl", "");
            }
        }
        return list;
    }

    @Transactional
    public void saveManualBillAnalysis(Long analysisNo,
                                       Integer memberNo,
                                       Integer energyTypeNo,
                                       String usageYm,
                                       Long usageAmount) {
        if (analysisNo == null || memberNo == null || energyTypeNo == null || usageYm == null || usageAmount == null) {
            throw new IllegalArgumentException("관리자 직접 입력 필수 항목이 누락되었습니다.");
        }

        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("analysisNo", analysisNo);
        paramMap.put("memberNo", memberNo);
        paramMap.put("energyTypeNo", energyTypeNo);
        paramMap.put("usageYm", usageYm);
        paramMap.put("usageAmount", usageAmount);

        int updated = billAnalysisMapper.updateManualBillAnalysis(paramMap);
        if (updated <= 0) {
            throw new RuntimeException("관리자 고지서 내역 업데이트에 실패했습니다.");
        }
    }
}