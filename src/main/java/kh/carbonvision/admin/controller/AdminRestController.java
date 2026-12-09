package kh.carbonvision.admin.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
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
    
    /**
     * 관리자 전체 회원 목록 조회 (GET /rest/admin/members)
     */
    @GetMapping("members")
    public ResponseEntity<Map<String,Object>> getAdminMembers(
            @RequestParam(value = "role", defaultValue = "ALL") String role,
            @RequestParam(value = "status", defaultValue = "ALL") String status,
            @RequestParam(value = "keyword", defaultValue = "") String keyword,
            @RequestParam(value = "sort", defaultValue = "latest") String sort,
            @RequestParam(value = "page", defaultValue = "1") int page,
            HttpSession session) {

        Member loginUser = (Member) session.getAttribute("loginUser");
        if (loginUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "로그인이 필요합니다."));
        }
        if (!"ADMIN".equals(loginUser.getMemberRole())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "message", "관리자 권한이 필요합니다."));
        }

        Map<String, Object> data = adminService.selectAdminMembers(role, status, keyword, sort, page);
        data.put("currentAdminNo", loginUser.getMemberNo());
        data.put("success", true);
        return ResponseEntity.ok(data);
    }

    /**
     * 회원 권한 변경 (PATCH /rest/admin/members/{memberNo}/role)
     */
    @PatchMapping("members/{memberNo}/role")
    public ResponseEntity<Map<String,Object>> updateMemberRole(
            @PathVariable("memberNo") int memberNo,
            @RequestBody Map<String, String> body,
            HttpSession session) {

        Member loginUser = (Member) session.getAttribute("loginUser");
        if (loginUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "로그인이 필요합니다."));
        }
        if (!"ADMIN".equals(loginUser.getMemberRole())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "message", "관리자 권한이 필요합니다."));
        }

        String newRole = (body != null) ? body.get("memberRole") : null;
        Map<String, Object> result = adminService.updateMemberRole(loginUser.getMemberNo(), memberNo, newRole);
        if (!Boolean.TRUE.equals(result.get("success"))) {
            return ResponseEntity.badRequest().body(result);
        }
        return ResponseEntity.ok(result);
    }

    /**
     * 회원 상태 변경 (PATCH /rest/admin/members/{memberNo}/status)
     */
    @PatchMapping("members/{memberNo}/status")
    public ResponseEntity<Map<String, Object>> updateMemberStatus(
            @PathVariable("memberNo") int memberNo,
            @RequestBody Map<String, String> body,
            HttpSession session) {

        Member loginUser = (Member) session.getAttribute("loginUser");
        if (loginUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "로그인이 필요합니다."));
        }
        if (!"ADMIN".equals(loginUser.getMemberRole())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "message", "관리자 권한이 필요합니다."));
        }

        String newStatus = (body != null) ? body.get("memberStatus") : null;
        Map<String, Object> result = adminService.updateMemberStatus(loginUser.getMemberNo(), memberNo, newStatus);
        if (!Boolean.TRUE.equals(result.get("success"))) {
            return ResponseEntity.badRequest().body(result);
        }
        return ResponseEntity.ok(result);
    }
}