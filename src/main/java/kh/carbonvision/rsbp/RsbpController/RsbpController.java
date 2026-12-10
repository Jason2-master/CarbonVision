package kh.carbonvision.rsbp.RsbpController;

import java.util.Map;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import kh.carbonvision.member.model.vo.Member;
import kh.carbonvision.rsbp.dto.HomeHygrometerDto;
import kh.carbonvision.rsbp.service.HomeHygrometerService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/rest/rsbp")
@RequiredArgsConstructor
public class RsbpController {

	private final HomeHygrometerService homeHygrometerService;

	@PostMapping("/data")
	public ResponseEntity<?> receiveData(@RequestBody HomeHygrometerDto payload) {
		// 라즈베리파이에서 memberNo를 안 보낼 경우 테스트용 회원 번호 기본값 설정
		// (실제 MEMBER 테이블에 존재하는 회원 번호로 맞추세요)
		if (payload.getMemberNo() == null) {
			payload.setMemberNo(1L);
		}

		System.out.println("=== 라즈베리 파이 수신 데이터 ===");
		System.out.println("회원 번호 : " + payload.getMemberNo());
		System.out.println("습도(%) : " + payload.getHumidity());
		System.out.println("온도(°C) : " + payload.getTemp());

		homeHygrometerService.saveMeasurement(payload);

		return ResponseEntity.ok(Map.of(
			"success", true,
			"message", "수신 및 DB 저장 완료"
		));
	}
	@GetMapping("/latest")
	public ResponseEntity<?> getLatestMeasurement(HttpSession session) {
	    Member loginUser = (Member) session.getAttribute("loginUser");
	    if (loginUser == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
	                .cacheControl(CacheControl.noStore())
	                .body(Map.of("success", false, "message", "로그인이 필요합니다."));
	    }
	    Long memberNo = (long) loginUser.getMemberNo();
	    HomeHygrometerDto data = homeHygrometerService.selectLatestMeasurement(memberNo);
	    if (data == null) {
	        return ResponseEntity.ok()
	                .cacheControl(CacheControl.noStore())
	                .body(Map.of("success", false, "message", "최근 수신된 센서 데이터가 없습니다."));
	    }
	    return ResponseEntity.ok()
	            .cacheControl(CacheControl.noStore())
	            .body(Map.of("success", true, "data", data));
	}
	
	@GetMapping("/trend")
	public ResponseEntity<?> getTrend(
			@RequestParam(value = "type", defaultValue = "daily") String type,
			HttpSession session) {

		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
					.cacheControl(CacheControl.noStore())
					.body(Map.of("success", false, "message", "로그인이 필요합니다."));
		}

		Long memberNo = (long) loginUser.getMemberNo();
		Map<String, Object> data = homeHygrometerService.getTrendData(memberNo, type);
		data.put("success", true);

		return ResponseEntity.ok()
				.cacheControl(CacheControl.noStore())
				.body(data);
	}
}