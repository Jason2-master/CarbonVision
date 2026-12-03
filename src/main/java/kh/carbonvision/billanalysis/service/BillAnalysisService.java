package kh.carbonvision.billanalysis.service;

import kh.carbonvision.billanalysis.dto.BillSaveRequestDto;
import kh.carbonvision.billanalysis.mapper.BillAnalysisMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
}