package kh.carbonvision.admin.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;
import kh.carbonvision.member.model.vo.Member;

@Controller
@RequestMapping("/admin")
public class AdminViewController {

    @GetMapping("myPage")
    public String adminMyPage(HttpSession session) {
        Member loginUser = (Member) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/member/logIn";
        }
        if (!"ADMIN".equals(loginUser.getMemberRole())) {
            return "redirect:/";
        }
        return "adminMyPage";
    }
    
    @GetMapping("members")
    public String adminMembersPage(HttpSession session) {
        Member loginUser = (Member) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/member/logIn";
        }
        if (!"ADMIN".equals(loginUser.getMemberRole())) {
            return "redirect:/";
        }
        return "adminMembers";
    }
}