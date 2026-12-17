package kh.carbonvision.member.contoller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import kh.carbonvision.member.model.vo.Member;

@Controller
@RequestMapping("/member")
public class MemberViewController {
	
	@Value("${kakao.client-id}")
	private String clientId;
	
	@Value("${kakao.redirect-uri}")
	private String redirectUri;
	
	@GetMapping("logIn")
	public String logInPage(HttpServletRequest request, HttpSession session) {
	    saveBeforeUrl(request, session);
	    return "logIn";
	}
	
	@GetMapping("logout")
	public String logout(HttpSession session) {
		session.invalidate();
		return "redirect:/home";
	}
	
	@GetMapping("enroll")
	public String enroll(HttpServletRequest request, HttpSession session) {
	    saveBeforeUrl(request, session);
	    return "enrollSelect";
	}
	
	@GetMapping("commonEnroll")
	public String commonEnroll() {
		return "commonEnroll";
	}
	
	@GetMapping("kakaoAuth")
	public String kakaoAuth() {
		String kakaoAuthUrl = "https://kauth.kakao.com/oauth/authorize"
							+"?client_id="+clientId
							+"&redirect_uri=" + redirectUri
							+"&response_type=code"
							+"&prompt=login";
		
		return "redirect:"+ kakaoAuthUrl;
	}
	
	@GetMapping("myPage")
	public String myPage(HttpSession session) {
	    Member loginUser = (Member) session.getAttribute("loginUser");
	    if (loginUser != null && "ADMIN".equals(loginUser.getMemberRole())) {
	        return "redirect:/admin/myPage";
	    }
	    return "myPage";
	}
	
	@GetMapping("withdraw")
	public String withdraw() {
		return "withdraw";
	}
	
	@GetMapping("kakaoEnroll")
	public String kakaoEnroll() {
		return "kakaoEnroll";
	}
	
	@GetMapping("info")
	public String Info() {
		return "info";
	}
	
	@GetMapping("findIdPwd")
	public String findIdPwd() {
		return "findIdPwd";
	}
	
	@GetMapping("point")
	public String pointPage() {
	    return "point";
	}
	
	@GetMapping("community")
	public String community(HttpSession session) {
	    Member loginUser = (Member) session.getAttribute("loginUser");
	    if (loginUser == null) {
	        return "redirect:/member/logIn";
	    }
	    return "community";
	}
	
	@GetMapping("season")
	public String season(HttpSession session) {
	    Member loginUser = (Member) session.getAttribute("loginUser");
	    if (loginUser == null) {
	        return "redirect:/member/logIn";
	    }
	    return "season";
	}
	
	private void saveBeforeUrl(HttpServletRequest request, HttpSession session) {
	    String referer = request.getHeader("Referer");
	    String origin = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();

	    // 우리 사이트 내부 주소이면서, 회원 관련 페이지(/member/...)가 아닐 때만 저장
	    if (referer != null && referer.startsWith(origin) && !referer.contains("/member/") && !referer.contains("/auth/")) {
	        session.setAttribute("beforeURL", referer);
	    }
	}
}
