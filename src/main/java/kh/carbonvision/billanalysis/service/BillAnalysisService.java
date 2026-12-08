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

        billAnalysisMapper.lockMember(dto.getMemberNo());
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
    @Transactional
    public void rejectBillAnalysis(Long analysisNo, Integer memberNo, String rejectReason) {
        if (analysisNo == null) {
            throw new IllegalArgumentException("반려할 고지서 번호가 누락되었습니다.");
        }

        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("analysisNo", analysisNo);
        paramMap.put("memberNo", memberNo);
        paramMap.put("rejectReason", rejectReason);

        int updated = billAnalysisMapper.updateRejectBillAnalysis(paramMap);
        if (updated <= 0) {
            throw new RuntimeException("반려 처리할 검토 대기 고지서를 찾지 못했습니다.");
        }
    }
    public List<Map<String, Object>> getFailedBillSubmissions() {
        List<Map<String, Object>> list = billAnalysisMapper.selectFailedBillSubmissions();
        for (Map<String, Object> row : list) {
            Object changeName = row.get("changeName");
            if (changeName != null && !changeName.toString().isBlank()) {
                row.put("imageUrl", "/api/bill-analysis/admin/image/" + changeName.toString());
            } else {
                row.put("imageUrl", "");
            }
        }
        return list;
    }
    
    public List<Map<String, Object>> getMemberBillHistory(Integer memberNo) {
    	if (memberNo == null) {
    		throw new IllegalArgumentException("회원 번호가 없습니다.");
    	}
    	return billAnalysisMapper.selectMemberBillHistory(memberNo);
    }
        
    @Transactional
    public void saveManualBillAnalysis(Long analysisNo,
                                       Integer memberNo,
                                       Integer energyTypeNo,
                                       String usageYm,
                                       Long usageAmount,
                                       Integer pointAmount,
                                       String pointReason) {
        if (analysisNo == null || memberNo == null || energyTypeNo == null || usageYm == null || usageAmount == null) {
            throw new IllegalArgumentException("관리자 직접 입력 필수 항목이 누락되었습니다.");
        }

        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("analysisNo", analysisNo);
        paramMap.put("memberNo", memberNo);
        paramMap.put("energyTypeNo", energyTypeNo);
        paramMap.put("usageYm", usageYm);
        paramMap.put("usageAmount", usageAmount);

        billAnalysisMapper.lockMember(memberNo);
        int updated = billAnalysisMapper.updateManualBillAnalysis(paramMap);
        if (updated <= 0) {
            throw new RuntimeException("관리자 고지서 내역 업데이트에 실패했습니다.");
        }

        billAnalysisMapper.clearPreviousAwards(paramMap);
        billAnalysisMapper.supersedePreviousBills(paramMap);

        if (pointAmount != null) {
            String tag = "[고지서#" + analysisNo + "]";
            String finalReason = (pointReason != null && !pointReason.isBlank())
                    ? (pointReason.startsWith(tag) ? pointReason : tag + " " + pointReason)
                    : tag + " " + usageYm + " 고지서 관리자 직접 입력 포인트 적립";

            Map<String, Object> pointParam = new HashMap<>();
            pointParam.put("analysisNo", analysisNo);
            pointParam.put("memberNo", memberNo);
            pointParam.put("pointAmount", pointAmount);
            pointParam.put("pointReason", finalReason);
            pointParam.put("reasonTag", tag);

            Long existingPointNo = billAnalysisMapper.selectPointHistoryNoByAnalysis(pointParam);
            if (existingPointNo != null) {
                pointParam.put("pointNo", existingPointNo);
                int pointUpdated = billAnalysisMapper.updatePointHistoryAmount(pointParam);
                if (pointUpdated <= 0) {
                    throw new RuntimeException("기존 포인트 내역 수정에 실패했습니다.");
                }
            } else {
                int pointInserted = billAnalysisMapper.insertPointHistory(pointParam);
                if (pointInserted <= 0) {
                    throw new RuntimeException("포인트 적립 내역 저장에 실패했습니다.");
                }
            }
        }
    }
}