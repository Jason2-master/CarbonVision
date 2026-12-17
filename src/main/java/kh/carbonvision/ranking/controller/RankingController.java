package kh.carbonvision.ranking.controller;

import java.time.Year;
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

    private static final int FIRST_SEASON = 2025;

    @GetMapping("/list")
    public String rankingList(@RequestParam(value = "period", defaultValue = "SEASON") String period,
                              @RequestParam(value = "season", required = false) Integer season,
                              Model model) {

        int thisYear = Year.now().getValue();

        if (period.equals("YEAR")) {
            period = "SEASON";
        }
        if (!period.equals("MONTH") && !period.equals("SEASON")) {
            period = "ALL";
        }

        if (season == null || season < FIRST_SEASON || season > thisYear) {
            season = thisYear;
        }

        ArrayList<Ranking> list = period.equals("SEASON")
                ? rankingService.selectRankingList(period, season)
                : rankingService.selectRankingList(period);

        ArrayList<Integer> seasons = new ArrayList<>();
        for (int y = FIRST_SEASON; y <= thisYear; y++) {
            seasons.add(y);
        }

        model.addAttribute("list", list);
        model.addAttribute("period", period);
        model.addAttribute("season", season);
        model.addAttribute("seasons", seasons);

        return "views/ranking/Ranking";
    }
}
