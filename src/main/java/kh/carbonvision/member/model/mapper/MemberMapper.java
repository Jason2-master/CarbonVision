package kh.carbonvision.member.model.mapper;

import java.util.HashMap;

import org.apache.ibatis.annotations.Mapper;

import kh.carbonvision.member.model.vo.Member;
import kh.carbonvision.member.model.vo.MemberAgreement;

@Mapper
public interface MemberMapper {

	Member logIn(Member m);

	int checkDuplicate(HashMap<String, String> map);

	int checkEmail(String email);


	int getTotalMemberCount();

	int insertMember(Member m);

	int insertMemberAgreement(MemberAgreement ma);

	int withdraw(int memberNo);

	int editInfo(Member m);

	Member selectId(String email);

	int resetPwd(Member m);

}
