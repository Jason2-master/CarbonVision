package kh.carbonvision.faq;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import kh.carbonvision.member.model.vo.Member;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/faq")
@RequiredArgsConstructor
public class FaqController {
	private final FaqService faqService;
	private boolean isAdmin(HttpSession session) {
		Member loginUser = (Member) session.getAttribute("loginUser");
		return loginUser != null && "ADMIN".equals(loginUser.getMemberRole());
	}
	private boolean isValid(Faq faq) {
		return faq.getQuestion() != null && !faq.getQuestion().isBlank() && faq.getQuestion().length() <= 1000
				&& faq.getAnswer() != null && !faq.getAnswer().isBlank() && faq.getAnswer().length() <= 3000;
	}
	@GetMapping({ "", "/list" })
	public String faqList(@RequestParam(value = "keyword", required = false) String keyword, Model model,
			HttpSession session) {
		model.addAttribute("faqList", faqService.selectFaqList(keyword));
		model.addAttribute("keyword", keyword);
		model.addAttribute("isAdmin", isAdmin(session));
		return "views/faq/faqList";
	}

	@GetMapping("/write")
	public String faqWrite(HttpSession session) {
		if (!isAdmin(session)) {
			return "redirect:/faq";
		}
		return "views/faq/faqWrite";
	}
	@PostMapping("/insert")
	public String insertFaq(Faq faq, HttpSession session, RedirectAttributes ra) {
		if (!isAdmin(session)) {
			return "redirect:/faq";
		}
		if (!isValid(faq)) {
			ra.addFlashAttribute("message", "질문과 답변을 올바르게 입력해 주세요.");
			return "redirect:/faq/write";
		}
		Member loginUser = (Member) session.getAttribute("loginUser");
		faq.setMemberNo(loginUser.getMemberNo());
		int result = faqService.insertFaq(faq);
		ra.addFlashAttribute("message", result > 0 ? "FAQ가 등록되었습니다." : "FAQ 등록에 실패했습니다.");
		return "redirect:/faq";
	}
	@GetMapping("/edit")
	public String faqEdit(@RequestParam("faqNo") long faqNo, HttpSession session, Model model) {
		if (!isAdmin(session)) {
			return "redirect:/faq";
		}
		Faq faq = faqService.selectFaqOne(faqNo);
		if (faq == null) {
			return "redirect:/faq";
		}
		model.addAttribute("faq", faq);
		return "views/faq/faqEdit";
	}
	@PostMapping("/update")
	public String updateFaq(Faq faq, HttpSession session, RedirectAttributes ra) {
		if (!isAdmin(session)) {
			return "redirect:/faq";
		}
		if (!isValid(faq)) {
			ra.addFlashAttribute("message", "질문과 답변을 올바르게 입력해 주세요.");
			return "redirect:/faq/edit?faqNo=" + faq.getFaqNo();
		}
		int result = faqService.updateFaq(faq);
		ra.addFlashAttribute("message", result > 0 ? "FAQ가 수정되었습니다." : "FAQ 수정에 실패했습니다.");
		return "redirect:/faq";
	}
	@PostMapping("/delete")
	public String deleteFaq(@RequestParam("faqNo") long faqNo, HttpSession session, RedirectAttributes ra) {
		if (!isAdmin(session)) {
			return "redirect:/faq";
		}
		int result = faqService.deleteFaq(faqNo);
		ra.addFlashAttribute("message", result > 0 ? "FAQ가 삭제되었습니다." : "FAQ 삭제에 실패했습니다.");
		return "redirect:/faq";
	}
}