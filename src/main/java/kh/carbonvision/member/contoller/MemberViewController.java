package kh.carbonvision.member.contoller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/member")
public class MemberViewController {

	@GetMapping("logIn")
	public String logInPage() {
		return "logIn";
	}
	
	@GetMapping("logout")
	public String logout(HttpSession session) {
		session.invalidate();
		return "redirect:/home";
	}
	
	@GetMapping("enroll")
	public String enroll() {
		return "enrollSelect";
	}
	
	@GetMapping("commonEnroll")
	public String commonEnroll() {
		return "commonEnroll";
	}
	
	@GetMapping("myPage")
	public String myPage() {
		return "myPage";
	}
	
	@GetMapping("withdraw")
	public String withdraw() {
		return "withdraw";
	}
}
