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