package kh.carbonvision.billanalysis.controller;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpSession;
import kh.carbonvision.billanalysis.dto.BillAnalysisDto;
import kh.carbonvision.billanalysis.dto.BillSaveRequestDto;
import kh.carbonvision.billanalysis.service.BillAnalysisService;
import kh.carbonvision.billanalysis.service.GeminiBillService;
import kh.carbonvision.member.model.vo.Member;

@RestController
@RequestMapping("/api/bill-analysis")
public class BillAnalysisController {

	private final GeminiBillService geminiBillService;
	private final BillAnalysisService billAnalysisService;

	@Value("${app.upload.bill-analysis-dir:C:/CarbonVision/uploads/bill-analysis/}")
	private String uploadDir;

	public BillAnalysisController(GeminiBillService geminiBillService,
								  BillAnalysisService billAnalysisService) {
		this.geminiBillService = geminiBillService;
		this.billAnalysisService = billAnalysisService;
	}

    @GetMapping("/admin/image/{name}")
    public ResponseEntity<?> reviewImage(@PathVariable("name") String name, HttpSession session) throws java.io.IOException {
        Member user = (Member) session.getAttribute("loginUser");
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getMemberRole())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if (!name.matches("(?i)[0-9a-f-]{36}\\.(png|jpe?g|webp)")) return ResponseEntity.notFound().build();
        Path path = Path.of(uploadDir).resolve(name);
        if (!Files.isRegularFile(path)) return ResponseEntity.notFound().build();
        String ext = name.substring(name.lastIndexOf('.') + 1).toLowerCase(java.util.Locale.ROOT);
        String type = ext.equals("jpg") || ext.equals("jpeg") ? "image/jpeg" : "image/" + ext;
        return ResponseEntity.ok().cacheControl(org.springframework.http.CacheControl.noStore())
                .contentType(MediaType.parseMediaType(type)).body(new FileSystemResource(path));
    }

	@PostMapping("/analyze")
	public ResponseEntity<?> analyze(
			@RequestParam(value = "files", required = false) List<MultipartFile> files,
			@RequestParam(value = "file", required = false) List<MultipartFile> singleFiles,
			HttpSession session
	) {
		Member loginUser = (Member) session.getAttribute("loginUser");
		Integer memberNo = (loginUser != null) ? loginUser.getMemberNo() : null;

		try {
			List<MultipartFile> targetFiles = new ArrayList<>();
			if (files != null && !files.isEmpty()) {
				targetFiles.addAll(files);
			} else if (singleFiles != null && !singleFiles.isEmpty()) {
				targetFiles.addAll(singleFiles);
			}

			List<MultipartFile> validFiles = targetFiles.stream()
					.filter(f -> f != null && !f.isEmpty())
					.toList();

			if (validFiles.isEmpty()) {
				return ResponseEntity.badRequest().body("고지서 이미지 파일이 없습니다.");
			}

			List<BillAnalysisDto> results = new ArrayList<>();
			for (MultipartFile file : validFiles) {
				try {
					BillAnalysisDto result = geminiBillService.analyzeBillImage(file);
					results.add(result);
				} catch (Exception analyzeEx) {
					saveFailedBillToFileAndDb(memberNo, file, null, null);
				}
			}

			if (results.isEmpty()) {
				return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
						.body("AI 분석에 실패하여 관리자 검토 대기 목록에 저장되었습니다.");
			}

			return ResponseEntity.ok(results);
		} catch (Exception e) {
			return ResponseEntity.internalServerError().body("AI 분석 오류: " + e.getMessage());
		}
	}

	@PostMapping("/request-review")
	public ResponseEntity<?> requestReview(
			@RequestParam(value = "files", required = false) List<MultipartFile> files,
			@RequestParam(value = "file", required = false) List<MultipartFile> singleFiles,
			@RequestParam(value = "energyTypeNo", required = false) Integer energyTypeNo,
			@RequestParam(value = "usageYm", required = false) String usageYm,
			@RequestParam(value = "reason", required = false) String reason,
			HttpSession session
	) {
		try {
			Member loginUser = (Member) session.getAttribute("loginUser");
			if (loginUser == null) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
			}

			List<MultipartFile> targetFiles = new ArrayList<>();
			if (files != null && !files.isEmpty()) {
				targetFiles.addAll(files);
			} else if (singleFiles != null && !singleFiles.isEmpty()) {
				targetFiles.addAll(singleFiles);
			}

			List<MultipartFile> validFiles = targetFiles.stream()
					.filter(f -> f != null && !f.isEmpty())
					.toList();

			if (validFiles.isEmpty()) {
				return ResponseEntity.badRequest().body("고지서 이미지 파일이 없습니다.");
			}

			for (MultipartFile file : validFiles) {
				saveFailedBillToFileAndDb(loginUser.getMemberNo(), file, energyTypeNo, usageYm);
			}

			return ResponseEntity.ok("관리자 검토 요청이 접수되었습니다.");
		} catch (Exception e) {
			return ResponseEntity.internalServerError().body("관리자 검토 요청 오류: " + e.getMessage());
		}
	}

	private void saveFailedBillToFileAndDb(Integer memberNo,
										   MultipartFile file,
										   Integer energyTypeNo,
										   String usageYm) throws Exception {
		if (memberNo == null) {
			throw new IllegalStateException("로그인 회원 정보가 없어 관리자 검토 요청을 저장할 수 없습니다.");
		}

		File dir = new File(uploadDir);
		if (!dir.exists()) {
			dir.mkdirs();
		}

		String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "bill.png";
		String ext = "";
		int dotIndex = originalName.lastIndexOf(".");
		if (dotIndex > -1) {
			ext = originalName.substring(dotIndex);
		}

		String changeName = UUID.randomUUID().toString() + ext;
		File dest = new File(dir, changeName);
		file.transferTo(dest);

		String resolvedYm = (usageYm != null && !usageYm.isBlank())
				? usageYm
				: LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
		Integer resolvedEnergyTypeNo = (energyTypeNo != null) ? energyTypeNo : 1;

		billAnalysisService.saveFailedBill(
				memberNo,
				resolvedYm,
				resolvedEnergyTypeNo,
				originalName,
				changeName,
				dest.getAbsolutePath()
		);
	}

	@PostMapping("/save")
	public ResponseEntity<?> save(@RequestBody BillSaveRequestDto dto, HttpSession session) {
		try {
			Member loginUser = (Member) session.getAttribute("loginUser");
			if (loginUser == null) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
			}

			dto.setMemberNo(loginUser.getMemberNo());
			billAnalysisService.saveBillAnalysis(dto);
			return ResponseEntity.ok("DB 저장 완료");
		} catch (Exception e) {
			return ResponseEntity.internalServerError().body("DB 저장 오류: " + e.getMessage());
		}
	}
	@GetMapping("/history")
	public ResponseEntity<?> getMyBillHistory(HttpSession session) {
		try {
			Member loginUser = (Member) session.getAttribute("loginUser");
			if (loginUser == null) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
			}
			return ResponseEntity.ok(billAnalysisService.getMemberBillHistory(loginUser.getMemberNo()));
		} catch (Exception e) {
			return ResponseEntity.internalServerError().body("고지서 내역 조회 오류: " + e.getMessage());
		}
	}
}