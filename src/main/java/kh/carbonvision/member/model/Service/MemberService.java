package kh.carbonvision.member.model.Service;

import java.util.HashMap;

import org.springframework.stereotype.Service;

import kh.carbonvision.member.model.mapper.MemberMapper;
import kh.carbonvision.member.model.vo.Member;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MemberService {
	
	private final MemberMapper mapper;

	public Member logIn(Member m) {
		return mapper.logIn(m);
	}

	public int checkDuplicate(HashMap<String, String> map) {
		return mapper.checkDuplicate(map);
	}

	public int checkEmail(String email) {
		return mapper.checkEmail(email);
	}

	public int getTotalMemberCount() {
	    return mapper.getTotalMemberCount();
	}		
}
