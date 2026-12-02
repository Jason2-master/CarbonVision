package kh.carbonvision.ranking.controller;

import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import kh.carbonvision.ranking.model.Ranking;
import kh.carbonvision.ranking.service.RankingService;

@Controller
@RequestMapping("/ranking")
public class RankingController {

    @Autowired
    private RankingService rankingService;

    @GetMapping("/list")
    public String rankingList(@RequestParam(value = "period", defaultValue = "ALL") String period,
                              Model model) {

        if (!period.equals("MONTH") && !period.equals("YEAR")) {
            period = "ALL";
        }

        ArrayList<Ranking> list = rankingService.selectRankingList(period);

        model.addAttribute("list", list);
        model.addAttribute("period", period);

        return "views/ranking/Ranking";
    }
}
