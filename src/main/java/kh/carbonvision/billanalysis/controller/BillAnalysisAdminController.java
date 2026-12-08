package kh.carbonvision.billanalysis.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpSession;
import kh.carbonvision.billanalysis.dto.BillSaveRequestDto;
import kh.carbonvision.billanalysis.service.BillAnalysisService;
import kh.carbonvision.member.model.vo.Member;

@Controller
public class BillAnalysisAdminController {

	private final BillAnalysisService billAnalysisService;

	public BillAnalysisAdminController(BillAnalysisService billAnalysisService) {
		this.billAnalysisService = billAnalysisService;
	}

	@PostMapping("/api/bill-analysis/admin/manual-save")
	@ResponseBody
	public ResponseEntity<?> manualSave(@ModelAttribute BillSaveRequestDto dto,
										@RequestParam(value = "analysisNo", required = false) Long analysisNo,
										@RequestParam(value = "usageAmount", required = false) Long usageAmount,
										@RequestParam(value = "pointAmount", required = false) Integer pointAmount,
										@RequestParam(value = "pointReason", required = false) String pointReason,
										@RequestParam(value = "adminMemo", required = false) String adminMemo,
										HttpSession session) {
		try {
			Member loginUser = (Member) session.getAttribute("loginUser");
			if (loginUser == null) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
			}
			if (!"ADMIN".equalsIgnoreCase(loginUser.getMemberRole())) {
				return ResponseEntity.status(HttpStatus.FORBIDDEN).body("관리자 권한이 필요합니다.");
			}
			if (dto.getMemberNo() == null) {
				return ResponseEntity.badRequest().body("대상 회원을 선택해 주세요.");
			}

			Long resolvedUsage = (usageAmount != null)
					? usageAmount
					: (dto.getUsageAmount() != null ? dto.getUsageAmount().longValue() : null);

			String combinedReason = pointReason;
			if (adminMemo != null && !adminMemo.isBlank()) {
				combinedReason = (combinedReason != null && !combinedReason.isBlank())
						? combinedReason + " (" + adminMemo.trim() + ")"
						: adminMemo.trim();
			}

			if (analysisNo == null || resolvedUsage == null || resolvedUsage < 0 || pointAmount == null || pointAmount < 0) {
				return ResponseEntity.badRequest().body("검토 건과 0 이상의 사용량·포인트를 입력해 주세요.");
			}
			billAnalysisService.saveManualBillAnalysis(analysisNo, dto.getMemberNo(), dto.getEnergyTypeNo(),
					dto.getUsageYm(), resolvedUsage, pointAmount, combinedReason);

			return ResponseEntity.ok(Map.of(
					"message", "고지서 저장 완료",
					"analysisNo", analysisNo != null ? analysisNo : 0,
					"memberNo", dto.getMemberNo(),
					"pointAmount", pointAmount != null ? pointAmount : 0,
					"pointReason", combinedReason != null ? combinedReason : ""
			));
		} catch (Exception e) {
			return ResponseEntity.internalServerError().body("관리자 직접 입력 저장 오류: " + e.getMessage());
		}
	}

	@PostMapping("/api/bill-analysis/admin/reject")
	@ResponseBody
	public ResponseEntity<?> rejectSubmission(@RequestParam("analysisNo") Long analysisNo,
											  @RequestParam(value = "memberNo", required = false) Integer memberNo,
											  @RequestParam(value = "rejectReason", required = false) String rejectReason,
											  @RequestParam(value = "adminMemo", required = false) String adminMemo,
											  HttpSession session) {
		try {
			Member loginUser = (Member) session.getAttribute("loginUser");
			if (loginUser == null) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
			}
			if (!"ADMIN".equalsIgnoreCase(loginUser.getMemberRole())) {
				return ResponseEntity.status(HttpStatus.FORBIDDEN).body("관리자 권한이 필요합니다.");
			}
			if (analysisNo == null) {
				return ResponseEntity.badRequest().body("반려할 고지서 번호가 누락되었습니다.");
			}

			String rawReason = (rejectReason != null && !rejectReason.isBlank()) ? rejectReason.trim()
					: ((adminMemo != null && !adminMemo.isBlank()) ? adminMemo.trim() : "");
			String finalReason = !rawReason.isBlank()
					? rawReason
					: "사진이 흐릿하여 고지서 내역을 확인할 수 없습니다. 다시 업로드해 주세요.";

			billAnalysisService.rejectBillAnalysis(analysisNo, memberNo, finalReason);

			return ResponseEntity.ok(Map.of(
					"message", "회원 검토 요청이 반려되었습니다.",
					"analysisNo", analysisNo,
					"rejectReason", finalReason
			));
		} catch (Exception e) {
			return ResponseEntity.internalServerError().body("고지서 반려 처리 오류: " + e.getMessage());
		}
	}
}