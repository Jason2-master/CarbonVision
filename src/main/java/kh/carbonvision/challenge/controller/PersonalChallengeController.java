package kh.carbonvision.challenge.controller;

import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;
import kh.carbonvision.challenge.model.PersonalChallenge;
import kh.carbonvision.challenge.service.PersonalChallengeService;
import kh.carbonvision.member.model.vo.Member;

@Controller
@RequestMapping("/challenge")
public class PersonalChallengeController {

    @Autowired
    private PersonalChallengeService personalChallengeService;

    // 개인 챌린지 목록 조회
    @GetMapping("/list")
    public String selectPersonalChallengeList(HttpSession session, Model model) {

        Member loginUser = (Member) session.getAttribute("loginUser");

        if (loginUser == null) {
            return "redirect:/member/logIn";
        }

        int memberNo = loginUser.getMemberNo();

        ArrayList<PersonalChallenge> list =
                personalChallengeService.selectPersonalChallengeList(memberNo);

        model.addAttribute("list", list);

        return "views/challenge/challengeList";
    }

    // 개인 챌린지 등록 화면 이동
    @GetMapping("/enrollForm")
    public String enrollForm(HttpSession session) {

        Member loginUser = (Member) session.getAttribute("loginUser");

        if (loginUser == null) {
            return "redirect:/member/logIn";
        }

        return "views/challenge/challengeEnrollForm";
    }

    // 개인 챌린지 등록 처리
    @PostMapping("/insert")
    public String insertPersonalChallenge(
            @ModelAttribute PersonalChallenge challenge,
            HttpSession session) {

        Member loginUser = (Member) session.getAttribute("loginUser");

        if (loginUser == null) {
            return "redirect:/member/logIn";
        }

        challenge.setMemberNo(loginUser.getMemberNo());

        int result = personalChallengeService.insertPersonalChallenge(challenge);

        if (result > 0) {
            return "redirect:/challenge/list";
        }

        return "redirect:/challenge/enrollForm";
    }

}
