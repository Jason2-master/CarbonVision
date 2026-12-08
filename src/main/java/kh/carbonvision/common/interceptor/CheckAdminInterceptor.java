package kh.carbonvision.common.interceptor;

import java.io.PrintWriter;

import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import kh.carbonvision.member.model.vo.Member;

public class CheckAdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        HttpSession session = request.getSession(false);
        Member loginUser = (session != null) ? (Member) session.getAttribute("loginUser") : null;

        if (loginUser == null) {
            response.setContentType("text/html; charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.println("<script>");
            out.println("alert('로그인이 필요합니다.');");
            out.println("location.href='/member/logIn';");
            out.println("</script>");
            out.flush();
            return false;
        }

        if (!"ADMIN".equals(loginUser.getMemberRole())) {
            response.setContentType("text/html; charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.println("<script>");
            out.println("alert('관리자만 접근할 수 있는 페이지입니다.');");
            out.println("location.href='/';");
            out.println("</script>");
            out.flush();
            return false;
        }

        return true;
    }
}