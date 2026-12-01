package kh.carbonvision.member.contoller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/member")
public class MemberViewController {

	@GetMapping("logIn")
	public String signInPage() {
		return "logIn";
	}
	
	@GetMapping("logout")
	public String logout(HttpSession session) {
		session.invalidate();
		return "index";
	}
	
	@GetMapping("enroll")
	public String enroll() {
		return "enroll";
	}
}
