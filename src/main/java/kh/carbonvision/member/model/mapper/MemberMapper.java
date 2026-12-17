package kh.carbonvision.member.model.mapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import kh.carbonvision.member.model.dto.EnergyUsageDto;
import kh.carbonvision.member.model.dto.MonthlyPoint;
import kh.carbonvision.member.model.dto.MyCommunityDto;
import kh.carbonvision.member.model.dto.SeasonRecordDto;
import kh.carbonvision.member.model.vo.Member;
import kh.carbonvision.member.model.vo.MemberAgreement;
import kh.carbonvision.member.model.vo.PointHistory;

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
	
	int selectPointHistoryCount(Map<String, Object> params);

	List<PointHistory> selectPointHistoryList(Map<String, Object> params);
	
	List<MonthlyPoint> selectMonthlyPointList(int memberNo);
	
	int selectMyBoardCount(int memberNo);

	List<MyCommunityDto> selectMyBoardList(
	        @Param("memberNo") int memberNo,
	        @Param("startRow") int startRow,
	        @Param("endRow") int endRow);

	int selectMyReplyCount(int memberNo);

	List<MyCommunityDto> selectMyReplyList(
	        @Param("memberNo") int memberNo,
	        @Param("startRow") int startRow,
	        @Param("endRow") int endRow);

	int selectMyLikeCount(int memberNo);

	List<MyCommunityDto> selectMyLikeList(
	        @Param("memberNo") int memberNo,
	        @Param("startRow") int startRow,
	        @Param("endRow") int endRow);
	
	List<EnergyUsageDto> selectEnergyUsageForComparison(
	        @Param("memberNo") int memberNo,
	        @Param("prevYear") String prevYear,
	        @Param("currYear") String currYear);
	
	List<SeasonRecordDto> selectSeasonRecordList(int memberNo);

}
