package kh.carbonvision.challenge.mapper;

import java.util.ArrayList;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import kh.carbonvision.challenge.model.PersonalChallenge;

@Mapper
public interface PersonalChallengeMapper {

    // 회원별 개인 챌린지 목록 조회
    ArrayList<PersonalChallenge> selectPersonalChallengeList(
            @Param("memberNo") int memberNo);
    
    // 개인 챌린지 등록
    int insertPersonalChallenge(PersonalChallenge challenge);

}
