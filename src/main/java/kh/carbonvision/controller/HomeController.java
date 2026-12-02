package kh.carbonvision.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import kh.carbonvision.member.model.Service.MemberService;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final MemberService memberService;

    @GetMapping({"/home"})
    public String home(Model model) {

        // 전체 회원 수 조회
        int totalMemberCount = memberService.getTotalMemberCount();

        // HTML로 회원 수 전달
        model.addAttribute("totalMemberCount", totalMemberCount);

        return "views/home";
    }
}
