package kh.carbonvision.usagestats.controller;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpSession;
import kh.carbonvision.member.model.vo.Member;
import kh.carbonvision.usagestats.model.service.UsageStatsService;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/usage-stats")
@RequiredArgsConstructor
public class UsageStatsController {

    private final UsageStatsService usageStatsService;

    @GetMapping
    public String usageStatsPage(
            @RequestParam(name = "year", required = false) Integer year,
            HttpSession session,
            Model model) {

        int selectedYear = (year != null) ? year : LocalDate.now().getYear();
        Long memberNo = resolveMemberNo(session);

        model.addAttribute("selectedYear", selectedYear);
        model.addAttribute("isLoggedIn", memberNo != null);
        return "views/usagestats/UsageStats";
    }

    @GetMapping("/api/monthly")
    @ResponseBody
    public ResponseEntity<?> getMonthlyStats(
            @RequestParam(name = "year") int year,
            HttpSession session) {

        Long memberNo = resolveMemberNo(session);

        // 비로그인 상태: 접근 허용하되 데이터는 전부 비어 있는(null) 상태로 반환
        if (memberNo == null) {
            List<Double> emptyMonths = Arrays.asList(new Double[12]);
            Map<String, Object> emptyResult = new LinkedHashMap<>();
            emptyResult.put("year", year);
            emptyResult.put("loggedIn", false);
            emptyResult.put("billPoint", 0);
            emptyResult.put("challengePoint", 0);
            emptyResult.put("totalPoint", 0);
            emptyResult.put("electric", emptyMonths);
            emptyResult.put("water", emptyMonths);
            emptyResult.put("gas", emptyMonths);
            return ResponseEntity.ok(emptyResult);
        }

        // 로그인 상태: 해당 회원의 사용량 데이터 조회 및 포인트 적립/합산
        Map<String, Object> result = usageStatsService.getMonthlyStats(memberNo, year);
        result.put("loggedIn", true);
        return ResponseEntity.ok(result);
    }

    private Long resolveMemberNo(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object loginObj = session.getAttribute("loginMember");
        if (loginObj == null) {
            loginObj = session.getAttribute("loginUser");
        }
        if (loginObj instanceof Member member) {
            Object noVal = member.getMemberNo();
            if (noVal instanceof Number num) {
                return num.longValue();
            }
            if (noVal != null) {
                return Long.valueOf(String.valueOf(noVal));
            }
        }
        return null;
    }
}