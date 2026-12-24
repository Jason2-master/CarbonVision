package kh.carbonvision.billanalysis.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kh.carbonvision.billanalysis.dto.BillSaveRequestDto;
import kh.carbonvision.billanalysis.mapper.BillAnalysisMapper;
import kh.carbonvision.usagestats.model.service.UsageStatsService;

@Service
public class BillAnalysisService {

    private final BillAnalysisMapper billAnalysisMapper;
    private final UsageStatsService usageStatsService; // 포인트 적립 서비스 추가

    public BillAnalysisService(BillAnalysisMapper billAnalysisMapper,
                               UsageStatsService usageStatsService) {

        this.billAnalysisMapper = billAnalysisMapper;
        this.usageStatsService = usageStatsService; // 의존성 주입
    }

    // AI 고지서 분석 결과 저장 및 포인트 즉시 적립
    @Transactional
    public void saveBillAnalysis(BillSaveRequestDto dto) {

        // 회원 번호 확인
        if (dto.getMemberNo() == null) {
            throw new IllegalArgumentException("회원 번호가 없습니다.");
        }

        // 필수 입력값 확인
        if (dto.getEnergyTypeNo() == null
                || dto.getUsageYm() == null
                || dto.getUsageAmount() == null) {

            throw new IllegalArgumentException(
                    "필수 분석 항목(에너지 유형, 사용년월, 사용량)이 누락되었습니다."
            );
        }

        // 회원 잠금
        billAnalysisMapper.lockMember(dto.getMemberNo());

        // 고지서 분석 결과 저장
        int inserted = billAnalysisMapper.insertBillAnalysis(dto);

        if (inserted <= 0) {
            throw new RuntimeException(
                    "고지서 저장에 실패했거나 이미 등록된 고지서입니다."
            );
        }

        // [추가] 고지서 저장 직후 포인트 계산 및 DB 적립
        usageStatsService.saveUsagePointsIfNotExists(
                dto.getMemberNo().longValue()
        );
    }

    // AI 분석 실패 고지서 저장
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

        // 분석 실패 고지서 저장
        int insertedBill =
                billAnalysisMapper.insertFailedBillAnalysis(billParam);

        if (insertedBill <= 0 || billParam.get("analysisNo") == null) {
            throw new RuntimeException(
                    "실패 고지서 BILL_ANALYSIS 저장에 실패했습니다."
            );
        }

        Map<String, Object> attachParam = new HashMap<>();

        attachParam.put("refNo", billParam.get("analysisNo"));
        attachParam.put("originalName", originalName);
        attachParam.put("changeName", changeName);
        attachParam.put("filePath", filePath);

        // 첨부파일 정보 저장
        int insertedAttach =
                billAnalysisMapper.insertBillAttachment(attachParam);

        if (insertedAttach <= 0) {
            throw new RuntimeException(
                    "고지서 ATTACHMENT 저장에 실패했습니다."
            );
        }
    }

    // 관리자 고지서 반려 처리
    @Transactional
    public void rejectBillAnalysis(Long analysisNo,
                                   Integer memberNo,
                                   String rejectReason) {

        if (analysisNo == null) {
            throw new IllegalArgumentException(
                    "반려할 고지서 번호가 누락되었습니다."
            );
        }

        Map<String, Object> paramMap = new HashMap<>();

        paramMap.put("analysisNo", analysisNo);
        paramMap.put("memberNo", memberNo);
        paramMap.put("rejectReason", rejectReason);

        // 반려 상태로 변경
        int updated =
                billAnalysisMapper.updateRejectBillAnalysis(paramMap);

        if (updated <= 0) {
            throw new RuntimeException(
                    "반려 처리할 검토 대기 고지서를 찾지 못했습니다."
            );
        }
    }

    // 관리자 검토 대기 고지서 목록 조회
    public List<Map<String, Object>> getFailedBillSubmissions() {

        List<Map<String, Object>> list =
                billAnalysisMapper.selectFailedBillSubmissions();

        for (Map<String, Object> row : list) {

            Object changeName = row.get("changeName");

            // 이미지 조회 URL 생성
            if (changeName != null
                    && !changeName.toString().isBlank()) {

                row.put("imageUrl",
                        "/api/bill-analysis/admin/image/"
                                + changeName.toString());

            } else {
                row.put("imageUrl", "");
            }
        }

        return list;
    }

    // 회원별 고지서 분석 내역 조회
    public List<Map<String, Object>> getMemberBillHistory(
            Integer memberNo) {

        if (memberNo == null) {
            throw new IllegalArgumentException("회원 번호가 없습니다.");
        }

        return billAnalysisMapper.selectMemberBillHistory(memberNo);
    }

    // 관리자 고지서 직접 입력 및 포인트 저장
    @Transactional
    public void saveManualBillAnalysis(Long analysisNo,
                                       Integer memberNo,
                                       Integer energyTypeNo,
                                       String usageYm,
                                       Long usageAmount,
                                       Integer pointAmount,
                                       String pointReason) {

        // 필수 입력값 확인
        if (analysisNo == null
                || memberNo == null
                || energyTypeNo == null
                || usageYm == null
                || usageAmount == null) {

            throw new IllegalArgumentException(
                    "관리자 직접 입력 필수 항목이 누락되었습니다."
            );
        }

        Map<String, Object> paramMap = new HashMap<>();

        paramMap.put("analysisNo", analysisNo);
        paramMap.put("memberNo", memberNo);
        paramMap.put("energyTypeNo", energyTypeNo);
        paramMap.put("usageYm", usageYm);
        paramMap.put("usageAmount", usageAmount);

        // 회원 잠금
        billAnalysisMapper.lockMember(memberNo);

        // 관리자 입력값으로 고지서 수정
        int updated =
                billAnalysisMapper.updateManualBillAnalysis(paramMap);

        if (updated <= 0) {
            throw new RuntimeException(
                    "관리자 고지서 내역 업데이트에 실패했습니다."
            );
        }

        // 기존 동일 연월 및 에너지 포인트 초기화
        billAnalysisMapper.clearPreviousAwards(paramMap);

        // 기존 동일 연월 및 에너지 사용량 교체 처리
        billAnalysisMapper.supersedePreviousBills(paramMap);

        // 관리자 포인트 적립 처리
        if (pointAmount != null) {

            String tag = "[고지서#" + analysisNo + "]";

            String finalReason =
                    (pointReason != null && !pointReason.isBlank())
                    ? (pointReason.startsWith(tag)
                        ? pointReason
                        : tag + " " + pointReason)
                    : tag + " " + usageYm
                        + " 고지서 관리자 직접 입력 포인트 적립";

            Map<String, Object> pointParam = new HashMap<>();

            pointParam.put("analysisNo", analysisNo);
            pointParam.put("memberNo", memberNo);
            pointParam.put("pointAmount", pointAmount);
            pointParam.put("pointReason", finalReason);
            pointParam.put("reasonTag", tag);

            // 기존 포인트 내역 확인
            Long existingPointNo =
                    billAnalysisMapper.selectPointHistoryNoByAnalysis(
                            pointParam
                    );

            if (existingPointNo != null) {

                // 기존 포인트 수정
                pointParam.put("pointNo", existingPointNo);

                int pointUpdated =
                        billAnalysisMapper.updatePointHistoryAmount(
                                pointParam
                        );

                if (pointUpdated <= 0) {
                    throw new RuntimeException(
                            "기존 포인트 내역 수정에 실패했습니다."
                    );
                }

            } else {

                // 신규 포인트 등록
                int pointInserted =
                        billAnalysisMapper.insertPointHistory(pointParam);

                if (pointInserted <= 0) {
                    throw new RuntimeException(
                            "포인트 적립 내역 저장에 실패했습니다."
                    );
                }
            }
        }
    }
}