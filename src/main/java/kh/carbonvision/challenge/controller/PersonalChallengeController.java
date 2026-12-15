package kh.carbonvision.challenge.controller;

import java.time.YearMonth;
import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import kh.carbonvision.challenge.model.ChallengeDetail;
import kh.carbonvision.challenge.model.PersonalChallenge;
import kh.carbonvision.challenge.service.PersonalChallengeService;
import kh.carbonvision.member.model.vo.Member;

@Controller
@RequestMapping("/challenge")
public class PersonalChallengeController {

    @Autowired
    private PersonalChallengeService personalChallengeService;

    // 개인 챌린지 목록 조회
    @GetMapping("/my")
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

    // 개인 챌린지 상세 조회
    @GetMapping("/detail/{personalChallengeNo}")
    public String challengeDetail(
            @PathVariable("personalChallengeNo") int personalChallengeNo,
            HttpSession session,
            Model model) {

        Member loginUser = (Member) session.getAttribute("loginUser");

        if (loginUser == null) {
            return "redirect:/member/logIn";
        }

        ChallengeDetail detail = personalChallengeService.selectChallengeDetail(
                personalChallengeNo, loginUser.getMemberNo());

        if (detail == null) {
            return "redirect:/challenge/my";
        }

        model.addAttribute("detail", detail);

        return "views/challenge/challengeDetail";
    }

    // 개인 챌린지 등록 화면
    @GetMapping("/list")
    public String enrollForm(
            @RequestParam(value = "month", required = false) String month,
            HttpSession session,
            Model model) {

        Member loginUser = (Member) session.getAttribute("loginUser");

        if (loginUser == null) {
            return "redirect:/member/logIn";
        }

        personalChallengeService.judgeChallenges(loginUser.getMemberNo());

        String selectedMonth = YearMonth.now().toString();

        if (month != null) {
            try {
                selectedMonth = YearMonth.parse(month).toString();
            } catch (java.time.format.DateTimeParseException e) {
                selectedMonth = YearMonth.now().toString();
            }
        }

        return showEnrollForm(model, loginUser.getMemberNo(), selectedMonth, null);
    }

    // 개인 챌린지 등록
    @PostMapping("/insert")
    public String insertChallenge(
            @RequestParam("preset") String preset,
            @RequestParam("month") String month,
            HttpSession session,
            Model model) {

        Member loginUser = (Member) session.getAttribute("loginUser");

        if (loginUser == null) {
            return "redirect:/member/logIn";
        }

        PersonalChallenge challenge = personalChallengeService.createChallenge(preset, month);

        if (challenge == null) {
            return showEnrollForm(model, loginUser.getMemberNo(), month, "도전할 달과 챌린지를 다시 선택해 주세요.");
        }

        challenge.setMemberNo(loginUser.getMemberNo());

        String errorMessage = personalChallengeService.checkChallenge(challenge);

        if (errorMessage != null) {
            return showEnrollForm(model, loginUser.getMemberNo(), month, errorMessage);
        }

        personalChallengeService.insertPersonalChallenge(challenge);

        return "redirect:/challenge/my";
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

        if (challenge == null || !"PROGRESS".equals(challenge.getStatus())) {
            return "redirect:/challenge/my";
        }

        String month = new java.text.SimpleDateFormat("yyyy-MM").format(challenge.getStartDate());

        return showUpdateForm(model, challenge, month, null);
    }

    // 개인 챌린지 수정
    @PostMapping("/update")
    public String updateChallenge(
            @RequestParam("personalChallengeNo") int personalChallengeNo,
            @RequestParam("preset") String preset,
            @RequestParam("month") String month,
            HttpSession session,
            Model model) {

        Member loginUser = (Member) session.getAttribute("loginUser");

        if (loginUser == null) {
            return "redirect:/member/logIn";
        }

        PersonalChallenge current =
                personalChallengeService.selectPersonalChallenge(
                        personalChallengeNo, loginUser.getMemberNo());

        if (current == null || !"PROGRESS".equals(current.getStatus())) {
            return "redirect:/challenge/my";
        }

        PersonalChallenge challenge = personalChallengeService.createChallenge(preset, month);

        if (challenge == null) {
            return showUpdateForm(model, current, month, "도전할 달과 챌린지를 다시 선택해 주세요.");
        }

        challenge.setPersonalChallengeNo(personalChallengeNo);
        challenge.setMemberNo(loginUser.getMemberNo());

        String errorMessage = personalChallengeService.checkChallenge(challenge);

        if (errorMessage != null) {
            return showUpdateForm(model, current, month, errorMessage);
        }

        personalChallengeService.updatePersonalChallenge(challenge);

        return "redirect:/challenge/my";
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

        return "redirect:/challenge/my";
    }

    private String showEnrollForm(Model model, int memberNo, String month, String errorMessage) {
        model.addAttribute("joined", personalChallengeService.selectJoinedChallenges(memberNo, month));
        model.addAttribute("presetList", personalChallengeService.selectPresetList(month));
        model.addAttribute("thisMonth", YearMonth.now().toString());
        model.addAttribute("month", month);
        model.addAttribute("errorMessage", errorMessage);
        return "views/challenge/challengeEnrollForm";
    }

    private String showUpdateForm(Model model, PersonalChallenge challenge, String month, String errorMessage) {
        showEnrollForm(model, challenge.getMemberNo(), month, errorMessage);
        model.addAttribute("challenge", challenge);
        return "views/challenge/challengeUpdateForm";
    }
}
