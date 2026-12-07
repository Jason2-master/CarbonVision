package kh.carbonvision.member.model.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kh.carbonvision.member.model.dto.PageInfo;
import kh.carbonvision.member.model.mapper.MemberMapper;
import kh.carbonvision.member.model.vo.Member;
import kh.carbonvision.member.model.vo.MemberAgreement;
import kh.carbonvision.member.model.vo.PointHistory;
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
	
	@Transactional
	public int insertMember(Member m, MemberAgreement ma) {
		int result1 = mapper.insertMember(m);
		if(result1 <= 0) {
			throw new RuntimeException("회원 정보 저장 실패");
		}
		ma.setMemberNo(m.getMemberNo());
		
		int result2 = mapper.insertMemberAgreement(ma);
		if(result2 <= 0) {
			throw new RuntimeException("약관 동의 저장 실패");
		}
		
		return result1 + result2;
	}

	public int withdraw(int memberNo) {
		return mapper.withdraw(memberNo);
	}

	public int editInfo(Member m) {
		return mapper.editInfo(m);
	}

	public Member selectId(String email) {
		return mapper.selectId(email);
	}

	public int resetPwd(Member m) {
		return mapper.resetPwd(m);
	}
	
	public Map<String, Object> selectPointHistoryPage(int memberNo, String startDate, String endDate, int page) {
	    Map<String, Object> params = new HashMap<>();
	    params.put("memberNo", memberNo);
	    params.put("startDate", startDate);
	    params.put("endDate", endDate);

	    int listCount = mapper.selectPointHistoryCount(params);
	    PageInfo pi = PageInfo.of(page, listCount, 10, 5); // 10건 기준 페이징, 페이지 버튼 5개씩 표시

	    List<PointHistory> list = Collections.emptyList();
	    if (listCount > 0) {
	        params.put("startRow", pi.getStartRow());
	        params.put("endRow", pi.getEndRow());
	        list = mapper.selectPointHistoryList(params);
	    }

	    Map<String, Object> result = new HashMap<>();
	    result.put("list", list);
	    result.put("pi", pi);
	    return result;
	}
}
