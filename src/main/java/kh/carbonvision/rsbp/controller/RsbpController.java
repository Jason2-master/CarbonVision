package kh.carbonvision.rsbp.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/rest/rsbp")
public class RsbpController {
	
	@PostMapping("/data")
	public ResponseEntity<Map<String, Object>> receiveData(@RequestBody Map<String, Object> payload){
		System.out.println("=== 라즈베리 파이 수신 데이터 ===");
        System.out.println("온습도계 명 : " + payload.get("deviceId"));
        System.out.println("습도(%) : " + payload.get("humidity"));
        System.out.println("온도(°C) : " + payload.get("temp"));
		
        return ResponseEntity.ok(Map.of(
        		"success", true,
        		"message", "수신 완료"
        ));
	}
}
