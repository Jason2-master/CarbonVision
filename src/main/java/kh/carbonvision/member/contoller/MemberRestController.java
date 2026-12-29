package kh.carbonvision.member.contoller;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpSession;
import kh.carbonvision.member.model.Service.MemberService;
import kh.carbonvision.member.model.vo.Member;
import kh.carbonvision.member.model.vo.MemberAgreement;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/rest/member")
public class MemberRestController {
	
	private final MemberService mService;
	private final JavaMailSender mailSender;
	private final BCryptPasswordEncoder bcrypt;
	private static final Logger loginLogger = LoggerFactory.getLogger("LOGIN_LOGGER");
	
	@PostMapping("logIn")
	public String logIn(@ModelAttribute Member m,HttpSession session) {
		Member loginUser = mService.logIn(m);
		if(loginUser != null && bcrypt.matches(m.getMemberPwd(), loginUser.getMemberPwd())) {
			loginUser.setMemberPwd(null);
			session.setAttribute("loginUser", loginUser);
			loginLogger.info("LOGIN_SUCCESS|memberNo={}|memberId={}|role={}|joinPath={}",
			        loginUser.getMemberNo(), loginUser.getMemberId(),
			        loginUser.getMemberRole(), loginUser.getJoinPath());
			session.setMaxInactiveInterval(60*60);
			return "success";
		}else {
			return "fail";
		}
	}
	
	@GetMapping("checkDuplicate")
	public int checkDuplicate(@RequestParam HashMap<String,String> map) {
		int count = mService.checkDuplicate(map);
		return count;
	}
	
	@PostMapping("email")
	public String checkEmail(@RequestParam("email") String email, HttpSession session) {
		Member loginUser = (Member)session.getAttribute("loginUser");
		int count = mService.checkEmail(email);
		if(loginUser == null && count > 0) {
			return "1";
		}else {
			
			StringBuilder random = new StringBuilder();
			for (int i = 0; i < 6; i++) {
				random.append((int) (Math.random() * 10));
			}
			
			String code = random.toString();
			
			session.setAttribute("emailVerifyCode", code);
			session.setAttribute("targetEmail", email);
			session.setAttribute("expireAt", System.currentTimeMillis() + (3 * 60 * 1000));
			
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			
			String subject = "[CarbonVision] 이메일 인증번호 안내";
			
			StringBuilder sb = new StringBuilder();
			sb.append("<h1 align='center'>CarbonVision 이메일 인증</h1>");
			sb.append("<div style='border: 3px solid skyblue; text-align: center; font-size: 15px; padding: 20px; width: 500px; margin: 0 auto;'>");
			sb.append("본 메일은 사용자의 이메일을 확인하기 위해 발송되었습니다.<br>");
			sb.append("아래 인증번호를 인증번호 입력란에 작성하여 확인해 주시기 바랍니다.<br><br>");
			sb.append("<span style='font-size: 30px; font-weight: bold; text-decoration: underline;'>");
			sb.append(code);
			sb.append("</span><br>");
			sb.append("</div>");
			
			String body = sb.toString();
			
			try {
				MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
				helper.setFrom("thum85866@gmail.com");
				helper.setTo(email);
				helper.setSubject(subject);
				helper.setText(body,true);
				mailSender.send(mimeMessage);
			} catch (MessagingException e) {
				e.printStackTrace();
				return "mailSendFail";
			}
			
			
			System.out.println(code);
			return "sent";
		}
	}
	
	@PostMapping("verifyEmail")
	public String verifyEmail(@RequestParam("email") String email, 
							  @RequestParam("code") String code,
	        				  HttpSession session){
		
		String savedCode = (String) session.getAttribute("emailVerifyCode");
	    String savedEmail = (String) session.getAttribute("targetEmail");
	    Long expireAt = (Long) session.getAttribute("expireAt");
	    
	    if (savedCode == null || savedEmail == null || expireAt == null) {
	        return "mismatch";
	    }
	    
	    if (System.currentTimeMillis() > expireAt) {
	        session.removeAttribute("emailVerifyCode");
	        session.removeAttribute("targetEmail");
	        session.removeAttribute("expireAt");
	        return "expired";
	    }
	    
	    if (!savedEmail.equals(email.trim())) {
	        return "mismatch";
	    }
	    
	    if (!savedCode.equals(code.trim())) {
	        return "mismatch";
	    }
	    
	    session.removeAttribute("emailVerifyCode");

	    return "matched";
	    
	}
	
	@PostMapping("enroll")
	public String memberEnroll(@RequestParam(value ="originProfile", required=false) MultipartFile profile,
								@RequestParam(value = "kakaoProfileUrl", required=false) String kakaoProfile,
								@ModelAttribute Member m, @ModelAttribute MemberAgreement ma,
								HttpSession session) {
		
		boolean isKakao = "KAKAO".equals(m.getJoinPath());
		
		if(isKakao) {
			Member kakaoTemp = (Member) session.getAttribute("kakaoTempUser");
			m.setMemberId(kakaoTemp.getMemberId());
			m.setEmail(kakaoTemp.getEmail());
			m.setMemberPwd(null);
		}else {
			m.setMemberPwd(bcrypt.encode(m.getMemberPwd()));
		}
		
		if(m.getName()!=null&&m.getName().isBlank()) {
			m.setName(null);
		}
		if(m.getPhone()!=null&&m.getPhone().isBlank()) {
			m.setPhone(null);
		}
		String renameProfile = null;
		File saveFile = null;
		String savePath = "C:\\profiles";
		
		
		
		if(profile != null && !profile.isEmpty()) {
			
			File folder = new File(savePath);
			if(!folder.exists()) {
				folder.mkdirs();
			}
			SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmssSSS");
			int ranNum = (int)(Math.random()*100000);
			String originalFileName = profile.getOriginalFilename();
			renameProfile = sdf.format(new Date()) + ranNum + originalFileName.substring(originalFileName.lastIndexOf("."));
			saveFile = new File(folder,renameProfile);
			try {
				profile.transferTo(saveFile);
			} catch (IllegalStateException | IOException e) {
				e.printStackTrace();
				return "fileSaveFail";
			}
		}else if(isKakao && kakaoProfile !=null && !kakaoProfile.isBlank() ) {
			renameProfile = kakaoProfile;
		}
		
		
		m.setProfile(renameProfile);
		
		
		try {
		    int result = mService.insertMember(m, ma);
		    if (result > 1) {
		    	if(isKakao) {
		    		session.removeAttribute("kakaoTempUser");
		    	}else {
		    		session.removeAttribute("targetEmail");
		    		session.removeAttribute("expireAt");
		    	}
		        return "success";
		    }
		} catch (Exception e) {
		    e.printStackTrace();
		}
		if (saveFile != null && saveFile.exists()) {
		    saveFile.delete();
		}
		return "fail";
	}
	
	@PutMapping("edit")
	public String editInfo(@ModelAttribute Member m, 
			@RequestParam(value ="originProfile", required=false) MultipartFile profile
			,@RequestParam(value = "profileAction", defaultValue = "keep") String profileAction,
			HttpSession session) {
		
		Member loginUser = (Member)session.getAttribute("loginUser");
		m.setMemberNo(loginUser.getMemberNo());
		m.setMemberId(loginUser.getMemberId());
		
		if(m.getName()!=null&&m.getName().isBlank()) {
			m.setName(null);
		}
		if(m.getPhone()!=null&&m.getPhone().isBlank()) {
			m.setPhone(null);
		}
		if(m.getMemberPwd() != null && !m.getMemberPwd().isBlank()) {
			m.setMemberPwd(bcrypt.encode(m.getMemberPwd()));
		}else {
			m.setMemberPwd(null);
		}
		
		
		String renameProfile = null;
		File saveFile = null;
		String savePath = "C:\\profiles";
		
		if(profile != null && !profile.isEmpty()) {
			File folder = new File(savePath);
			if(!folder.exists()) {
				folder.mkdirs();
			}
			SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmssSSS");
			int ranNum = (int)(Math.random()*100000);
			String originalFileName = profile.getOriginalFilename();
			renameProfile = 
					sdf.format(new Date()) + ranNum 
					+ originalFileName.substring(originalFileName.lastIndexOf("."));
			saveFile = new File(folder,renameProfile);
			m.setProfile(renameProfile);
			try {
				profile.transferTo(saveFile);
			} catch (IllegalStateException | IOException e) {
				e.printStackTrace();
				return "fileSaveFail";
			}
		}
		
		if(profileAction.equals("keep")) {
			m.setProfile(loginUser.getProfile());
		}
		if(profileAction.equals("default")) {
			m.setProfile(null);
		}
		
		int result = mService.editInfo(m);
		if(result > 0) {
			session.setAttribute("loginUser", mService.logIn(m));
			if(profileAction.equals("upload") || profileAction.equals("default")) {
				deleteLocalProfile(loginUser.getProfile());
			}
			return "success";
		}else {
			deleteLocalProfile(renameProfile);
			return "fail";
		}
	}
	
	// 로컬 프로필 삭제 헬퍼 (외부 카카오 URL 보호)
	private void deleteLocalProfile(String profileName) {
		if(profileName == null || profileName.isBlank()) {
			return;
		}
		if(profileName.startsWith("http")) {
			return;
		}
		String targetPath = "C:\\profiles";
		File f = new File(targetPath,profileName);
		if(f.exists()) {
			f.delete();
		}
		
	}
	
	@PostMapping("findEmail")
	public String findEmail(@RequestParam("email") String email, HttpSession session) {
		int count = mService.checkEmail(email);
		if(count <= 0) {
			return "0";
		}else {
			
			StringBuilder random = new StringBuilder();
			for (int i = 0; i < 6; i++) {
				random.append((int) (Math.random() * 10));
			}
			
			String code = random.toString();
			
			session.setAttribute("emailVerifyCode", code);
			session.setAttribute("targetEmail", email);
			session.setAttribute("expireAt", System.currentTimeMillis() + (3 * 60 * 1000));
			
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			
			String subject = "[CarbonVision] 이메일 인증번호 안내";
			
			StringBuilder sb = new StringBuilder();
			sb.append("<h1 align='center'>CarbonVision 이메일 인증</h1>");
			sb.append("<div style='border: 3px solid skyblue; text-align: center; font-size: 15px; padding: 20px; width: 500px; margin: 0 auto;'>");
			sb.append("본 메일은 사용자의 이메일을 확인하기 위해 발송되었습니다.<br>");
			sb.append("아래 인증번호를 인증번호 입력란에 작성하여 확인해 주시기 바랍니다.<br><br>");
			sb.append("<span style='font-size: 30px; font-weight: bold; text-decoration: underline;'>");
			sb.append(code);
			sb.append("</span><br>");
			sb.append("</div>");
			
			String body = sb.toString();
			
			try {
				MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
				helper.setFrom("thum85866@gmail.com");
				helper.setTo(email);
				helper.setSubject(subject);
				helper.setText(body,true);
				mailSender.send(mimeMessage);
			} catch (MessagingException e) {
				e.printStackTrace();
				return "mailSendFail";
			}
			
			
			System.out.println(code);
			return "sent";
		}
	}
	
	@GetMapping("selectId")
	public Map<String, String> selectId(HttpSession session){
		Map<String,String> map = new HashMap<>();
		
		String email = (String)session.getAttribute("targetEmail");
		Long expireAt = (Long)session.getAttribute("expireAt");
		
		if (email == null || expireAt == null) {
	        map.put("status", "unauthorized");
	        return map;
	    }
		
		if(System.currentTimeMillis() > expireAt) {
			session.removeAttribute("targetEmail");
	        session.removeAttribute("expireAt");
			map.put("status", "expired");
			return map;
		}
		
		Member m = mService.selectId(email);
		if(m != null) {
			map.put("memberId", m.getMemberId());
			map.put("joinPath", m.getJoinPath());
			map.put("status","ok");
			session.removeAttribute("targetEmail");
	        session.removeAttribute("expireAt");
		}else {
			map.put("status", "notFound");
		}
		
		return map;
	}
	
	@PatchMapping("resetPwd")
	public String resetPwd(@ModelAttribute Member m) {
		if(m.getMemberPwd() == null || m.getMemberPwd().isBlank()) {
			return "fail";
		}
		m.setMemberPwd(bcrypt.encode(m.getMemberPwd()));
		int result = mService.resetPwd(m);
		if(result > 0) {
			return "success";
		}else {
			return "fail";
		}
		
	}
	
	@PatchMapping("withdraw")
	public String withdraw(HttpSession session) {
		int memberNo = ((Member)session.getAttribute("loginUser")).getMemberNo();
		int result = mService.withdraw(memberNo);
		if(result > 0) {
			return "success";
		}else {
			return "fail";
		}
	}
	
	@GetMapping("point")
	public ResponseEntity<Map<String, Object>> getPointHistory(
	        @RequestParam(value = "page", defaultValue = "1") int page,
	        @RequestParam(value = "startDate", required = false) String startDate,
	        @RequestParam(value = "endDate", required = false) String endDate,
	        HttpSession session) {

	    Member loginUser = (Member) session.getAttribute("loginUser");
	    if (loginUser == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
	                .body(Map.of("success", false, "message", "로그인이 필요합니다."));
	    }

	    String cleanStart = (startDate != null && !startDate.isBlank()) ? startDate.trim() : null;
	    String cleanEnd = (endDate != null && !endDate.isBlank()) ? endDate.trim() : null;

	    if (cleanStart != null && cleanEnd != null) {
	        try {
	            LocalDate start = LocalDate.parse(cleanStart);
	            LocalDate end = LocalDate.parse(cleanEnd);
	            LocalDate today = LocalDate.now();
	            LocalDate fiveYearsAgo = today.minusYears(5);

	            if (start.isAfter(end)) {
	                return ResponseEntity.badRequest()
	                        .body(Map.of("success", false, "message", "시작일은 종료일보다 늦을 수 없습니다."));
	            }
	            if (start.isBefore(fiveYearsAgo)) {
	                return ResponseEntity.badRequest()
	                        .body(Map.of("success", false, "message", "최대 조회 기간은 조회일 기준 5년 이내입니다."));
	            }
	        } catch (DateTimeParseException e) {
	            return ResponseEntity.badRequest()
	                    .body(Map.of("success", false, "message", "날짜 형식이 올바르지 않습니다. (YYYY-MM-DD)"));
	        }
	    }

	    Map<String, Object> data = mService.selectPointHistoryPage(
	            loginUser.getMemberNo(), cleanStart, cleanEnd, page);
	    data.put("success", true);

	    return ResponseEntity.ok(data);
	}
	
	@GetMapping("myPage")
	public ResponseEntity<Map<String,Object>> getMyPageDashboard(HttpSession session) {
	    Member loginUser = (Member) session.getAttribute("loginUser");
	    if (loginUser == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
	                .body(Map.of("success", false, "message", "로그인이 필요합니다."));
	    }

	    Map<String, Object> data = mService.selectMyPageDashboard(loginUser.getMemberNo());
	    data.put("success", true);
	    return ResponseEntity.ok(data);
	}
	
	@GetMapping("community")
	public ResponseEntity<Map<String, Object>> getMyCommunity(
	        @RequestParam(value = "tab", defaultValue = "board") String tab,
	        @RequestParam(value = "page", defaultValue = "1") int page,
	        HttpSession session) {

	    Member loginUser = (Member) session.getAttribute("loginUser");
	    if (loginUser == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
	                .body(Map.of("success", false, "message", "로그인이 필요합니다."));
	    }

	    Map<String, Object> data = mService.selectMyCommunity(loginUser.getMemberNo(), tab, page);
	    data.put("success", true);
	    return ResponseEntity.ok(data);
	}
	
	@GetMapping("energy-comparison")
	public ResponseEntity<?> getEnergyComparison(HttpSession session) {
	    Member loginUser = (Member) session.getAttribute("loginUser");
	    if (loginUser == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
	                .cacheControl(CacheControl.noStore())
	                .body(Map.of("success", false, "message", "로그인이 필요합니다."));
	    }

	    Map<String, Object> data = mService.selectEnergyComparison(loginUser.getMemberNo());
	    data.put("success", true);

	    return ResponseEntity.ok()
	            .cacheControl(CacheControl.noStore())
	            .body(data);
	}
	
	@GetMapping("season")
	public ResponseEntity<?> getSeasonRecords(HttpSession session) {
	    Member loginUser = (Member) session.getAttribute("loginUser");
	    if (loginUser == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
	                .body(Map.of("success", false, "message", "로그인이 필요합니다."));
	    }

	    Map<String, Object> data = mService.selectSeasonRecords(loginUser.getMemberNo());
	    data.put("success", true);
	    return ResponseEntity.ok(data);
	}
}
