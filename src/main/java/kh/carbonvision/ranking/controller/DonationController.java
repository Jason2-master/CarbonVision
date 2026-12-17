package kh.carbonvision.ranking.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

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
}