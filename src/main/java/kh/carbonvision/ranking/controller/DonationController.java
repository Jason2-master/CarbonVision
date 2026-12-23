package kh.carbonvision.ranking.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;

import jakarta.servlet.http.HttpSession;
import kh.carbonvision.member.model.vo.Member;
import kh.carbonvision.ranking.service.DonationService;

@Controller
public class DonationController {

    @Autowired
    private DonationService donationService;

    @GetMapping("/donation")
    public String donation(HttpSession session, Model model) {
        Member loginUser = (Member) session.getAttribute("loginUser");
        int memberNo = loginUser == null ? 0 : loginUser.getMemberNo();
        int myRank = donationService.myRank(memberNo);

        model.addAttribute("season", donationService.prevSeason());
        model.addAttribute("myRank", myRank);
        model.addAttribute("isWinner", myRank >= 1 && myRank <= 3);
        model.addAttribute("isAdmin", loginUser != null && "ADMIN".equals(loginUser.getMemberRole()));
        model.addAttribute("seedJson", donationService.seedJson(memberNo));
        return "views/donation/Donation";
    }

    /** 기부처 선택 (1~3등만) */
    @PostMapping("/donation/choose")
    public ResponseEntity<String> choose(@RequestParam("targetNo") int targetNo, HttpSession session) {
        Member loginUser = (Member) session.getAttribute("loginUser");
        if (loginUser == null) {
            return error(HttpStatus.UNAUTHORIZED, "로그인이 필요해요.");
        }
        String err = donationService.choose(loginUser.getMemberNo(), targetNo);
        return result(err, loginUser);
    }

    /** 닉네임 공개 동의 저장 (1~3등만) */
    @PostMapping("/donation/consent")
    public ResponseEntity<String> consent(@RequestParam("consentYn") String consentYn,
            @RequestParam(value = "promoYn", defaultValue = "N") String promoYn, HttpSession session) {
        Member loginUser = (Member) session.getAttribute("loginUser");
        if (loginUser == null) {
            return error(HttpStatus.UNAUTHORIZED, "로그인이 필요해요.");
        }
        String err = donationService.consent(loginUser.getMemberNo(), consentYn, promoYn);
        return result(err, loginUser);
    }

    /** 동의 답 지우기 (답 바꾸기) */
    @PostMapping("/donation/consent/reset")
    public ResponseEntity<String> resetConsent(HttpSession session) {
        Member loginUser = (Member) session.getAttribute("loginUser");
        if (loginUser == null) {
            return error(HttpStatus.UNAUTHORIZED, "로그인이 필요해요.");
        }
        String err = donationService.resetConsent(loginUser.getMemberNo());
        return result(err, loginUser);
    }

    // ---------- 관리자: 기부 확정 (/admin/** 은 관리자 인터셉터도 거침) ----------

    @GetMapping("/admin/donation")
    public String adminDonation(HttpSession session, Model model,
            @RequestParam(value = "msg", required = false) String msg) {
        if (!isAdmin(session)) {
            return "redirect:/";
        }
        model.addAttribute("season", donationService.prevSeason());
        model.addAttribute("rows", donationService.adminRows());
        model.addAttribute("canConfirm", donationService.canConfirm());
        model.addAttribute("open", donationService.isOpen());
        model.addAttribute("deadline", donationService.deadline());
        model.addAttribute("today", donationService.today());
        model.addAttribute("msg", msg);
        return "views/donation/adminDonation";
    }

    @PostMapping("/admin/donation/confirm")
    public String adminConfirm(@RequestParam(value = "memberNo", required = false) List<Integer> memberNo,
            @RequestParam(value = "donatedName", required = false) List<String> donatedName, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/";
        }
        if (memberNo == null || donatedName == null) {
            return "redirect:/admin/donation?msg=" + enc("확정할 내용이 없어요.");
        }
        String err = donationService.confirm(memberNo, donatedName);
        return "redirect:/admin/donation?msg=" + enc(err == null ? "기부를 확정했어요." : err);
    }

    /** 확정한 기부처명 수정 (관리자) */
    @PostMapping("/admin/donation/update")
    public String adminUpdate(@RequestParam("memberNo") int memberNo,
            @RequestParam("donatedName") String donatedName, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/";
        }
        String err = donationService.updateDonatedName(memberNo, donatedName);
        return "redirect:/admin/donation?msg=" + enc(err == null ? "기부처명을 수정했어요." : err);
    }

    private boolean isAdmin(HttpSession session) {
        Member loginUser = (Member) session.getAttribute("loginUser");
        return loginUser != null && "ADMIN".equals(loginUser.getMemberRole());
    }

    private String enc(String s) {
        return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8);
    }

    private ResponseEntity<String> result(String err, Member loginUser) {
        if (err != null) {
            return error(HttpStatus.FORBIDDEN, err);
        }
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
                .body(donationService.seedJsonFor(loginUser));
    }

    private ResponseEntity<String> error(HttpStatus status, String msg) {
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON)
                .body("{\"error\":\"" + msg + "\"}");
    }
}