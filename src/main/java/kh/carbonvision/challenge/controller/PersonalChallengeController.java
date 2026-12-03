package kh.carbonvision.challenge.controller;

import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import kh.carbonvision.challenge.model.EnergyType;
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
    public String challengeList(HttpSession session, Model model) {

        Member loginUser = (Member) session.getAttribute("loginUser");

        if (loginUser == null) {
            return "redirect:/member/logIn";
        }

        personalChallengeService.judgeChallenges(loginUser.getMemberNo());

        ArrayList<PersonalChallenge> list =
                personalChallengeService.selectPersonalChallengeList(loginUser.getMemberNo());

        model.addAttribute("list", list);

        return "views/challenge/challengeList";
    }

    // 개인 챌린지 등록 화면
    @GetMapping("/enrollForm")
    public String enrollForm(HttpSession session, Model model) {

        Member loginUser = (Member) session.getAttribute("loginUser");

        if (loginUser == null) {
            return "redirect:/member/logIn";
        }

        ArrayList<EnergyType> energyTypeList =
                personalChallengeService.selectEnergyTypeList();

        model.addAttribute("energyTypeList", energyTypeList);

        return "views/challenge/challengeEnrollForm";
    }

    // 개인 챌린지 등록
    @PostMapping("/insert")
    public String insertChallenge(
            @ModelAttribute PersonalChallenge challenge,
            HttpSession session,
            Model model) {

        Member loginUser = (Member) session.getAttribute("loginUser");

        if (loginUser == null) {
            return "redirect:/member/logIn";
        }

        if (challenge.getStartDate() == null
                || challenge.getEndDate() == null
                || challenge.getStartDate().after(challenge.getEndDate())
                || !isSameMonth(challenge)) {

            ArrayList<EnergyType> energyTypeList =
                    personalChallengeService.selectEnergyTypeList();

            model.addAttribute("energyTypeList", energyTypeList);
            model.addAttribute("errorMessage", "챌린지는 한 달짜리입니다. 시작일과 종료일을 같은 달로 정해 주세요.");

            return "views/challenge/challengeEnrollForm";
        }

        if (isPastMonth(challenge)) {

            model.addAttribute("energyTypeList", personalChallengeService.selectEnergyTypeList());
            model.addAttribute("errorMessage", "지난달 챌린지는 등록할 수 없습니다. 이번 달 이후로 정해 주세요.");

            return "views/challenge/challengeEnrollForm";
        }

        challenge.setMemberNo(loginUser.getMemberNo());

        int result = personalChallengeService.insertPersonalChallenge(challenge);

        if (result > 0) {
            return "redirect:/challenge/list";
        }

        return "redirect:/challenge/enrollForm";
    }

    // 개인 챌린지 수정 화면
    @GetMapping("/updateForm/{personalChallengeNo}")
    public String updateForm(
            @PathVariable("personalChallengeNo") int personalChallengeNo,
            HttpSession session,
            Model model) {

        Member loginUser = (Member) session.getAttribute("loginUser");

        if (loginUser == null) {
            return "redirect:/member/logIn";
        }

        PersonalChallenge challenge =
                personalChallengeService.selectPersonalChallenge(
                        personalChallengeNo, loginUser.getMemberNo());

        if (challenge == null) {
            return "redirect:/challenge/list";
        }

        ArrayList<EnergyType> energyTypeList =
                personalChallengeService.selectEnergyTypeList();

        model.addAttribute("challenge", challenge);
        model.addAttribute("energyTypeList", energyTypeList);

        return "views/challenge/challengeUpdateForm";
    }

    // 개인 챌린지 수정
    @PostMapping("/update")
    public String updateChallenge(
            @ModelAttribute PersonalChallenge challenge,
            HttpSession session,
            Model model) {

        Member loginUser = (Member) session.getAttribute("loginUser");

        if (loginUser == null) {
            return "redirect:/member/logIn";
        }

        if (challenge.getStartDate() == null
                || challenge.getEndDate() == null
                || challenge.getStartDate().after(challenge.getEndDate())
                || !isSameMonth(challenge)) {

            ArrayList<EnergyType> energyTypeList =
                    personalChallengeService.selectEnergyTypeList();

            model.addAttribute("challenge", challenge);
            model.addAttribute("energyTypeList", energyTypeList);
            model.addAttribute("errorMessage", "챌린지는 한 달짜리입니다. 시작일과 종료일을 같은 달로 정해 주세요.");

            return "views/challenge/challengeUpdateForm";
        }

        if (isPastMonth(challenge)) {

            model.addAttribute("challenge", challenge);
            model.addAttribute("energyTypeList", personalChallengeService.selectEnergyTypeList());
            model.addAttribute("errorMessage", "지난달로는 수정할 수 없습니다. 이번 달 이후로 정해 주세요.");

            return "views/challenge/challengeUpdateForm";
        }

        challenge.setMemberNo(loginUser.getMemberNo());

        int result = personalChallengeService.updatePersonalChallenge(challenge);

        if (result > 0) {
            return "redirect:/challenge/list";
        }

        return "redirect:/challenge/list";
    }

    // 개인 챌린지 삭제
    @PostMapping("/delete")
    public String deleteChallenge(
            @RequestParam("personalChallengeNo") int personalChallengeNo,
            HttpSession session) {

        Member loginUser = (Member) session.getAttribute("loginUser");

        if (loginUser == null) {
            return "redirect:/member/logIn";
        }

        personalChallengeService.deletePersonalChallenge(
                personalChallengeNo,
                loginUser.getMemberNo()
        );

        return "redirect:/challenge/list";
    }

    private boolean isSameMonth(PersonalChallenge challenge) {
        java.text.SimpleDateFormat month = new java.text.SimpleDateFormat("yyyy-MM");
        return month.format(challenge.getStartDate()).equals(month.format(challenge.getEndDate()));
    }

    private boolean isPastMonth(PersonalChallenge challenge) {
        java.text.SimpleDateFormat month = new java.text.SimpleDateFormat("yyyy-MM");
        return month.format(challenge.getStartDate()).compareTo(month.format(new java.util.Date())) < 0;
    }
}
