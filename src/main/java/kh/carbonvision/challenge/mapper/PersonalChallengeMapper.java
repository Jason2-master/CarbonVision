package kh.carbonvision.challenge.mapper;

import java.util.ArrayList;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import kh.carbonvision.challenge.model.ChallengeParticipation;
import kh.carbonvision.challenge.model.EnergyType;
import kh.carbonvision.challenge.model.PersonalChallenge;

@Mapper
public interface PersonalChallengeMapper {

    // 회원별 개인 챌린지 목록 조회
    ArrayList<PersonalChallenge> selectPersonalChallengeList(
            @Param("memberNo") int memberNo);

    // 개인 챌린지 등록
    int insertPersonalChallenge(PersonalChallenge challenge);

    // 에너지 종류 목록 조회
    ArrayList<EnergyType> selectEnergyTypeList();

    // 개인 챌린지 번호로 상세 조회
    PersonalChallenge selectPersonalChallenge(
            @Param("personalChallengeNo") int personalChallengeNo,
            @Param("memberNo") int memberNo);

    // 개인 챌린지 수정
    int updatePersonalChallenge(PersonalChallenge challenge);

    // 개인 챌린지 삭제
    int deletePersonalChallenge(
            @Param("personalChallengeNo") int personalChallengeNo,
            @Param("memberNo") int memberNo);

    java.math.BigDecimal selectBillUsage(
            @Param("memberNo") int memberNo,
            @Param("energyTypeNo") int energyTypeNo,
            @Param("usageYm") String usageYm);

    int updateChallengeResult(PersonalChallenge challenge);

    int selectChallengePointSum(
            @Param("memberNo") int memberNo,
            @Param("reason") String reason);

    ArrayList<ChallengeParticipation> selectParticipationList(
            @Param("month") String month);

    int insertChallengePoint(
            @Param("memberNo") int memberNo,
            @Param("point") int point,
            @Param("reason") String reason);
}
