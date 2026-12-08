package kh.carbonvision.admin.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import kh.carbonvision.admin.model.service.AdminService;
import kh.carbonvision.member.model.vo.Member;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/rest/admin")
@RequiredArgsConstructor
public class AdminRestController {

    private final AdminService adminService;

    @GetMapping("myPage")
    public ResponseEntity<Map<String,Object>> getAdminDashboard(
            @RequestParam(value = "period", defaultValue = "1w") String period,
            HttpSession session) {

    	ResponseEntity<Map<String,Object>> authError = checkAdminAuth(session);
        if (authError != null) {
            return authError;
        }

        Map<String, Object> data = adminService.selectAdminDashboard(period);
        data.put("success", true);
        return ResponseEntity.ok(data);
    }

    @GetMapping("login-stats")
    public ResponseEntity<Map<String,Object>> getLoginStats(
            @RequestParam(value = "period", defaultValue = "1w") String period,
            HttpSession session) {

    	ResponseEntity<Map<String,Object>> authError = checkAdminAuth(session);
        if (authError != null) {
            return authError;
        }

        ArrayList<Map<String, Object>> loginStats = adminService.getLoginStats(period);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("loginStats", loginStats);
        return ResponseEntity.ok(result);
    }

    private ResponseEntity<Map<String,Object>> checkAdminAuth(HttpSession session) {
        Member loginUser = (Member) session.getAttribute("loginUser");
        if (loginUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "로그인이 필요합니다."));
        }
        if (!"ADMIN".equals(loginUser.getMemberRole())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "message", "관리자 권한이 필요합니다."));
        }
        return null;
    }
}