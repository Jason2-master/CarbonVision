package kh.carbonvision.inquiry;

import java.util.UUID;
import java.nio.charset.StandardCharsets;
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
@RequestMapping("/support")
@RequiredArgsConstructor
public class InquiryController {
    private final InquiryService inquiryService;
    private Member getLoginUser(HttpSession session) {
        return (Member) session.getAttribute("loginUser");
    }
    private String getCsrfToken(HttpSession session) {
        String token = (String) session.getAttribute("supportCsrfToken");
        if (token == null) {
            token = UUID.randomUUID().toString();
            session.setAttribute("supportCsrfToken", token);
        }
        return token;
    }
    private boolean isValidCsrfToken(HttpSession session, String token) {
        String sessionToken = (String) session.getAttribute("supportCsrfToken");
        return sessionToken != null && token != null && sessionToken.equals(token);
    }
    @GetMapping({"", "/list"})
    public String inquiryList(HttpSession session, Model model) {
        Member loginUser = getLoginUser(session);
        if (loginUser == null) {
            return "redirect:/member/logIn";
        }
        model.addAttribute("inquiryList", inquiryService.selectInquiryList(loginUser));
        model.addAttribute("isAdmin", inquiryService.isAdmin(loginUser));
        return "views/inquiry/inquiryList";
    }
    @GetMapping("/write")
    public String inquiryWrite(HttpSession session, Model model) {
        if (getLoginUser(session) == null) {
            return "redirect:/member/logIn";
        }
        model.addAttribute("supportCsrfToken", getCsrfToken(session));
        return "views/inquiry/inquiryWrite";
    }
    @PostMapping("/insert")
    public String insertInquiry(Inquiry inquiry,
            @RequestParam(value = "supportCsrfToken", required = false) String token,
            HttpSession session, RedirectAttributes ra) {
        Member loginUser = getLoginUser(session);
        if (loginUser == null) {
            return "redirect:/member/logIn";
        }
        if (!isValidCsrfToken(session, token)) {
            ra.addFlashAttribute("message", "잘못된 요청입니다. 다시 시도해 주세요.");
            return "redirect:/support/write";
        }
        if (inquiry.getTitle() == null || inquiry.getTitle().isBlank()
        		|| inquiry.getTitle().getBytes(StandardCharsets.UTF_8).length > 300
                || inquiry.getContent() == null || inquiry.getContent().isBlank()
                || inquiry.getContent().getBytes(StandardCharsets.UTF_8).length > 4000) {
            ra.addFlashAttribute("message", "문의 제목과 내용을 올바르게 입력해 주세요.");
            return "redirect:/support/write";
        }
        int result = inquiryService.insertInquiry(inquiry, loginUser);
        ra.addFlashAttribute("message", result > 0 ? "문의가 등록되었습니다." : "문의 등록에 실패했습니다.");
        return "redirect:/support";
    }
    @GetMapping("/detail")
    public String inquiryDetail(@RequestParam("inquiryNo") long inquiryNo,
            HttpSession session, Model model, RedirectAttributes ra) {
        Member loginUser = getLoginUser(session);
        if (loginUser == null) {
            return "redirect:/member/logIn";
        }
        Inquiry inquiry = inquiryService.selectInquiryOne(inquiryNo, loginUser);
        if (inquiry == null) {
            ra.addFlashAttribute("message", "존재하지 않거나 접근할 수 없는 문의입니다.");
            return "redirect:/support";
        }
        model.addAttribute("inquiry", inquiry);
        model.addAttribute("replyList", inquiryService.selectReplyList(inquiryNo, loginUser));
        model.addAttribute("isAdmin", inquiryService.isAdmin(loginUser));
        if (inquiryService.isAdmin(loginUser)) {
            model.addAttribute("supportCsrfToken", getCsrfToken(session));
        }
        return "views/inquiry/inquiryDetail";
    }
    @PostMapping("/reply")
    public String insertReply(InquiryReply reply,
            @RequestParam(value = "supportCsrfToken", required = false) String token,
            HttpSession session, RedirectAttributes ra) {
        Member loginUser = getLoginUser(session);
        if (loginUser == null) {
            return "redirect:/member/logIn";
        }
        if (!inquiryService.isAdmin(loginUser)) {
            ra.addFlashAttribute("message", "관리자만 답변을 등록할 수 있습니다.");
            return "redirect:/support";
        }
        if (!isValidCsrfToken(session, token)) {
            ra.addFlashAttribute("message", "잘못된 요청입니다. 다시 시도해 주세요.");
            return "redirect:/support";
        }
        if (reply.getContent() == null || reply.getContent().isBlank()
        		|| reply.getContent().getBytes(StandardCharsets.UTF_8).length > 2000) {
            ra.addFlashAttribute("message", "답변 내용을 올바르게 입력해 주세요.");
            return "redirect:/support/detail?inquiryNo=" + reply.getInquiryNo();
        }
        int result = inquiryService.insertReply(reply, loginUser);
        ra.addFlashAttribute("message", result > 0 ? "답변이 등록되었습니다." : "답변 등록에 실패했습니다.");
        return "redirect:/support/detail?inquiryNo=" + reply.getInquiryNo();
    }
}