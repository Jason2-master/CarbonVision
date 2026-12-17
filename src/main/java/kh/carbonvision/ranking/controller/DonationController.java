package kh.carbonvision.ranking.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DonationController {

    @GetMapping("/donation")
    public String donation() {
        return "views/donation/Donation";
    }
}