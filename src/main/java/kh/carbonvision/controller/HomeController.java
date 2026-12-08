package kh.carbonvision.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;
import kh.carbonvision.billanalysis.service.BillAnalysisService;
import kh.carbonvision.board.service.BoardService;
import kh.carbonvision.board.vo.Board;
import kh.carbonvision.carbonstats.CarbonStatsService;
import kh.carbonvision.challenge.service.PersonalChallengeService;
import kh.carbonvision.faq.Faq;
import kh.carbonvision.faq.FaqService;
import kh.carbonvision.member.model.Service.MemberService;
import kh.carbonvision.member.model.vo.Member;
import kh.carbonvision.notice.Notice;
import kh.carbonvision.notice.NoticeService;
import kh.carbonvision.ranking.model.Ranking;
import kh.carbonvision.ranking.service.RankingService;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class HomeController {

	private final MemberService memberService;
	private final RankingService rankingService;
	private final NoticeService noticeService;
	private final CarbonStatsService carbonStatsService;
	private final PersonalChallengeService personalChallengeService;
	private final BoardService boardService;
	private final FaqService faqService;
	private final BillAnalysisService billAnalysisService;

	@GetMapping("/bill-analysis")
	public String billAnalysisPage(HttpSession session, Model model) {
		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser != null && "ADMIN".equalsIgnoreCase(loginUser.getMemberRole())) {
			model.addAttribute("submissions", billAnalysisService.getFailedBillSubmissions());
			return "views/billanalysis/admin-manual";
		}
		return "views/billanalysis/BillAnalysis";
	}

	@GetMapping({ "/","/home" })
	public String home(Model model) {
		int totalMemberCount = memberService.getTotalMemberCount();
		model.addAttribute("totalMemberCount", totalMemberCount);
		long totalIssuedPoint = rankingService.getTotalIssuedPoint();
		model.addAttribute("totalIssuedPoint", totalIssuedPoint);
		ArrayList<Ranking> rankingList = rankingService.selectRankingList("ALL");
		if (rankingList.size() > 3) {
			rankingList = new ArrayList<>(rankingList.subList(0, 3));
		}
		model.addAttribute("rankingList", rankingList);
		ArrayList<Notice> noticeList = noticeService.selectNoticeList();
		if (noticeList.size() > 5) {
			noticeList = new ArrayList<>(noticeList.subList(0, 5));
		}
		model.addAttribute("noticeList", noticeList);
		model.addAttribute("carbonStats", carbonStatsService.getMonthlySummary());
		model.addAttribute("dailyCarbonStats", carbonStatsService.getDailySummary());
		model.addAttribute("challengeList", personalChallengeService.selectPresetList());
		List<Board> communityList = boardService.selectBoardList(0, null, null, "latest", 1, 3);
		model.addAttribute("communityList", communityList);
		List<Faq> faqList = faqService.selectFaqList(null);
		if (faqList.size() > 3) {
			faqList = new ArrayList<>(faqList.subList(0, 3));
		}
		model.addAttribute("faqList", faqList);
		return "views/home";
	}
}