package kh.carbonvision.notice;

import java.util.ArrayList;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpSession;
import kh.carbonvision.member.model.vo.Member;

@Controller
@RequiredArgsConstructor
@RequestMapping("/notice")
public class NoticeController {
	private final NoticeService nService;
	@GetMapping("/list")
	public String noticeList(Model model) {
		ArrayList<Notice> noticeList = nService.selectNoticeList();
		model.addAttribute("noticeList", noticeList);
		return "views/notice/noticeList";
	}
	@GetMapping("/detail/{noticeNo}")
	public String noticeDetail(@PathVariable("noticeNo") long noticeNo, Model model) {
		Notice notice = nService.selectNotice(noticeNo);
		if (notice == null) {
			return "redirect:/notice/list";
		}
		model.addAttribute("notice", notice);
		return "views/notice/noticeDetail";
	}
	private boolean isAdmin(HttpSession session) {
		Member loginUser = (Member) session.getAttribute("loginUser");
		return loginUser != null && "ADMIN".equals(loginUser.getMemberRole());
	}
	@GetMapping("/write")
	public String noticeWrite(HttpSession session) {

		if (!isAdmin(session)) {
			return "redirect:/notice/list";
		}

		return "views/notice/noticeWrite";
	}

	@PostMapping("/insert")
	public String insertNotice(Notice notice, HttpSession session) {
		if (!isAdmin(session)) {
			return "redirect:/notice/list";
		}
		Member loginUser = (Member) session.getAttribute("loginUser");
		if (notice.getTitle() == null || notice.getTitle().isBlank()) {
			return "redirect:/notice/write";
		}
		notice.setMemberNo(loginUser.getMemberNo());
		int result = nService.insertNotice(notice);
		if (result > 0) {
			return "redirect:/notice/list";
		}
		return "redirect:/notice/write";
	}
	@GetMapping("/edit/{noticeNo}")
	public String noticeEdit(@PathVariable("noticeNo") long noticeNo, HttpSession session, Model model) {
		if (!isAdmin(session)) {
			return "redirect:/notice/list";
		}
		Notice notice = nService.selectNotice(noticeNo);
		if (notice == null) {
			return "redirect:/notice/list";
		}
		model.addAttribute("notice", notice);
		return "views/notice/noticeEdit";
	}
	@PostMapping("/update")
	public String updateNotice(Notice notice, HttpSession session) {
		if (!isAdmin(session)) {
			return "redirect:/notice/list";
		}
		if (notice.getTitle() == null || notice.getTitle().isBlank()) {
			return "redirect:/notice/edit/" + notice.getNoticeNo();
		}
		int result = nService.updateNotice(notice);
		if (result > 0) {
			return "redirect:/notice/detail/" + notice.getNoticeNo();
		}
		return "redirect:/notice/list";
	}
	@PostMapping("/delete/{noticeNo}")
	public String deleteNotice(@PathVariable("noticeNo") long noticeNo, HttpSession session) {
		if (!isAdmin(session)) {
			return "redirect:/notice/list";
		}
		nService.deleteNotice(noticeNo);
		return "redirect:/notice/list";
	}
}