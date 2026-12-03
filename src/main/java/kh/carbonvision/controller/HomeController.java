package kh.carbonvision.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import kh.carbonvision.member.model.Service.MemberService;
import kh.carbonvision.ranking.model.Ranking;
import kh.carbonvision.ranking.service.RankingService;

@Controller
public class HomeController {

    @Autowired
    private MemberService memberService;

    @Autowired
    private RankingService rankingService;

    @GetMapping("/home")
    public String home(Model model) {
        try {
            // 전체 회원 수 조회 (예외 방어)
            int totalMemberCount = 0;
            try {
                totalMemberCount = memberService.getTotalMemberCount();
            } catch (Exception e) {
                e.printStackTrace();
            }

            // 전체 포인트 랭킹 조회 및 null 방어
            List<Ranking> rankingList = rankingService.selectRankingList("ALL");
            if (rankingList == null) {
                rankingList = new ArrayList<>();
            }

            // HTML로 데이터 전달
            model.addAttribute("totalMemberCount", totalMemberCount);
            model.addAttribute("rankingList", rankingList);

        } catch (Exception e) {
            e.printStackTrace();
            // 에러 발생 시에도 빈 리스트를 전달하여 템플릿 파싱 에러 방지
            model.addAttribute("totalMemberCount", 0);
            model.addAttribute("rankingList", new ArrayList<>());
        }

        return "views/home";
    }
}