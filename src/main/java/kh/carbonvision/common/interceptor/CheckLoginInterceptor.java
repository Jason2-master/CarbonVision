package kh.carbonvision.common.interceptor;

import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import kh.carbonvision.member.model.vo.Member;

public class CheckLoginInterceptor implements HandlerInterceptor {
	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
			throws Exception {
		HttpSession session = request.getSession();
		Member loginUser = (Member)session.getAttribute("loginUser");
		
		if(loginUser == null) {
			response.setContentType("text/html; charset=UTF-8");
			response.getWriter().write("<script>alert('"+"로그인 세션이 만료되어 로그인 화면으로 넘어갑니다"+"'); location.href='/member/logIn'</script>");
			return false;
			
		}
		
		return HandlerInterceptor.super.preHandle(request, response, handler);
	}
}
