package kh.carbonvision.billanalysis.controller;

import jakarta.servlet.http.HttpSession;
import kh.carbonvision.billanalysis.dto.BillAnalysisDto;
import kh.carbonvision.billanalysis.dto.BillSaveRequestDto;
import kh.carbonvision.billanalysis.service.BillAnalysisService;
import kh.carbonvision.billanalysis.service.GeminiBillService;
import kh.carbonvision.member.model.vo.Member;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/bill-analysis")
public class BillAnalysisController {

    private final GeminiBillService geminiBillService;
    private final BillAnalysisService billAnalysisService;

    public BillAnalysisController(GeminiBillService geminiBillService,
                                  BillAnalysisService billAnalysisService) {
        this.geminiBillService = geminiBillService;
        this.billAnalysisService = billAnalysisService;
    }

    @PostMapping("/analyze")
    public ResponseEntity<?> analyze(@RequestParam("file") MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return ResponseEntity.badRequest().body("고지서 이미지 파일이 없습니다.");
            }
            BillAnalysisDto result = geminiBillService.analyzeBillImage(file);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("AI 분석 오류: " + e.getMessage());
        }
    }

    @PostMapping("/save")
    public ResponseEntity<?> save(@RequestBody BillSaveRequestDto dto, HttpSession session) {
        try {
            Member loginUser = (Member) session.getAttribute("loginUser");
            if (loginUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
            }

            // Member VO의 실제 getter명에 맞춰 수정하세요 (예: loginUser.getMemberNo())
            dto.setMemberNo(loginUser.getMemberNo());

            billAnalysisService.saveBillAnalysis(dto);
            return ResponseEntity.ok("DB 저장 완료");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("DB 저장 오류: " + e.getMessage());
        }
    }
}