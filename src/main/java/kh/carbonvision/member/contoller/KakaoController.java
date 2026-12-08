package kh.carbonvision.member.contoller;



import java.util.HashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClient;

import jakarta.servlet.http.HttpSession;
import kh.carbonvision.member.model.Service.MemberService;
import kh.carbonvision.member.model.dto.KakaoTokenDto;
import kh.carbonvision.member.model.dto.KakaoUserDto;
import kh.carbonvision.member.model.vo.Member;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/auth/kakao")
@RequiredArgsConstructor
public class KakaoController {
	private final RestClient restClient = RestClient.create();
	private final MemberService mService;
	private static final Logger loginLogger = LoggerFactory.getLogger("LOGIN_LOGGER");
	
	@Value("${kakao.client-id}")
	private String clientId;
	
	@Value("${kakao.redirect-uri}")
	private String redirectUri;
	
	@GetMapping("callback")
	public ResponseEntity<String> kakaoCallback(
			@RequestParam(value = "code", required = false) String code,
			@RequestParam(value = "error", required = false) String error,
			HttpSession session
			) {
		if(error != null || code == null) {
			return ResponseEntity
					.status(HttpStatus.BAD_REQUEST)
					.header(HttpHeaders.CONTENT_TYPE, "text/html; charset=UTF-8")
		            .body("<script>alert('카카오로그인에 실패했습니다.'); location.href='/member/logIn';</script>");
		}
		
		KakaoTokenDto token = null;
		KakaoUserDto user = null;
		
		try {
			MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
			params.add("grant_type", "authorization_code");
			params.add("client_id", clientId);
			params.add("redirect_uri", redirectUri);
			params.add("code", code);
			
			token = restClient.post()
					.uri("https://kauth.kakao.com/oauth/token")
					.contentType(MediaType.APPLICATION_FORM_URLENCODED)
					.body(params)
					.retrieve()
					.body(KakaoTokenDto.class);
			
			if(token == null || token.getAccess_token() == null) {
				return ResponseEntity
						.status(HttpStatus.BAD_REQUEST)
						.header(HttpHeaders.CONTENT_TYPE, "text/html; charset=UTF-8")
						.body("<script>alert('카카오로그인에 실패했습니다.'); location.href='/member/logIn';</script>");
			}
			
			user = restClient.get()
					.uri("https://kapi.kakao.com/v2/user/me")
					.header(HttpHeaders.AUTHORIZATION, "Bearer " + token.getAccess_token())
					.retrieve()
					.body(KakaoUserDto.class);
			
			if(user == null || user.getId() == null) {
				return ResponseEntity
						.status(HttpStatus.BAD_REQUEST)
						.header(HttpHeaders.CONTENT_TYPE, "text/html; charset=UTF-8")
						.body("<script>alert('카카오로그인에 실패했습니다.'); location.href='/member/logIn';</script>");
			}
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity
					.status(HttpStatus.BAD_REQUEST)
					.header(HttpHeaders.CONTENT_TYPE, "text/html; charset=UTF-8")
					.body("<script>alert('카카오로그인에 실패했습니다.'); location.href='/member/logIn';</script>");
		}
		
		String memberId = "kakao_" + user.getId();
		String email = user.getKakao_account().getEmail();
		KakaoUserDto.Profile profile = user.getKakao_account().getProfile();
		String nickname = profile.getNickname();
		String profileImg = profile.getProfile_image_url();
		
		Member m = new Member();
		m.setMemberId(memberId);
		m.setEmail(email);
		m.setNickname(nickname);
		m.setProfile(profileImg);
		m.setJoinPath("KAKAO");
		Member loginUser = mService.logIn(m);
		
		if(loginUser != null) {
		    loginUser.setMemberPwd(null);
		    session.setAttribute("loginUser", loginUser);
		    loginLogger.info("LOGIN_SUCCESS|memberNo={}|memberId={}|role={}|joinPath={}",
		            loginUser.getMemberNo(), loginUser.getMemberId(),
		            loginUser.getMemberRole(), loginUser.getJoinPath());
		    session.setMaxInactiveInterval(60 * 60);
		    System.out.println(loginUser);
		    String beforeURL = (String) session.getAttribute("beforeURL");
		    session.removeAttribute("beforeURL");
		    String targetUrl = (beforeURL != null) ? beforeURL : "/home";

		    return ResponseEntity
		            .status(HttpStatus.FOUND)
		            .header(HttpHeaders.LOCATION, targetUrl)
		            .build();
		}else {
			// 1. 탈퇴한 카카오 회원 차단 (logIn은 null이지만 DB에 MEMBER_ID가 존재)
		    HashMap<String, String> map = new HashMap<>();
		    map.put("column", "MEMBER_ID");
		    map.put("value", memberId);

		    if (mService.checkDuplicate(map) > 0) {
		        return ResponseEntity
		                .status(HttpStatus.FORBIDDEN)
		                .header(HttpHeaders.CONTENT_TYPE, "text/html; charset=UTF-8")
		                .body("<script>alert('탈퇴한 계정입니다.'); location.href='/member/logIn';</script>");
		    }

		    // 2. 일반 회원과 이메일 중복 차단
		    if (email != null && mService.checkEmail(email) > 0) {
		        return ResponseEntity
		                .status(HttpStatus.CONFLICT)
		                .header(HttpHeaders.CONTENT_TYPE, "text/html; charset=UTF-8")
		                .body("<script>alert('이미 가입된 이메일입니다. 기존 계정으로 로그인해 주세요.'); location.href='/member/logIn';</script>");
		    }

		    // 3. 신규 회원 -> 임시 세션 보관 후 추가 약관/가입 화면으로 이동
		    session.setAttribute("kakaoTempUser", m);
		    return ResponseEntity
		            .status(HttpStatus.FOUND)
		            .header(HttpHeaders.LOCATION, "/member/kakaoEnroll")
		            .build();
		}
	}
}
