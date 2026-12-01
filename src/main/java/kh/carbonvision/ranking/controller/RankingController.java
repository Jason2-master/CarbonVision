package kh.carbonvision.ranking.controller;

import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import kh.carbonvision.ranking.model.Ranking;
import kh.carbonvision.ranking.service.RankingService;

@RestController
public class RankingController {

    @Autowired
    private RankingService rankingService;

    @GetMapping("/ranking")
    public ArrayList<Ranking> selectRankingList() {

        return rankingService.selectRankingList();

    }
}