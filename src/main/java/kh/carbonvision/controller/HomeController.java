package kh.carbonvision.controller;

import java.util.ArrayList;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import kh.carbonvision.member.model.Service.MemberService;
import kh.carbonvision.ranking.model.Ranking;
import kh.carbonvision.ranking.service.RankingService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final MemberService memberService;

    // 랭킹 서비스 추가
    private final RankingService rankingService;

    @GetMapping({"/home"})
    public String home(Model model) {

        // 전체 회원 수 조회
        int totalMemberCount = memberService.getTotalMemberCount();

        // HTML로 회원 수 전달
        model.addAttribute("totalMemberCount", totalMemberCount);

        // 전체 랭킹 조회
        ArrayList<Ranking> rankingList =
                rankingService.selectRankingList("ALL");

        // 상위 3명만 추출
        if (rankingList.size() > 3) {
            rankingList = new ArrayList<>(rankingList.subList(0, 3));
        }

        // HTML로 랭킹 전달
        model.addAttribute("rankingList", rankingList);

        return "views/home";
    
        
        
    }
<<<<<<< HEAD
}
=======
    @GetMapping("/bill-analysis")
    public String billAnalysisPage(Model model) {
        model.addAttribute("activeMenu", "bill-analysis");
        return "views/billanalysis/BillAnalysis";
    }
    
}
>>>>>>> 2afb4d5b5276878047ddddbbc8dfa0275d3f9ba7
