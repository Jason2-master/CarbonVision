package kh.carbonvision.challenge.service;

import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kh.carbonvision.challenge.mapper.PersonalChallengeMapper;
import kh.carbonvision.challenge.model.EnergyType;
import kh.carbonvision.challenge.model.PersonalChallenge;

@Service
public class PersonalChallengeService {

    @Autowired
    private PersonalChallengeMapper personalChallengeMapper;

    // 회원별 개인 챌린지 목록 조회
    public ArrayList<PersonalChallenge> selectPersonalChallengeList(int memberNo) {
        return personalChallengeMapper.selectPersonalChallengeList(memberNo);
    }

    // 개인 챌린지 등록
    public int insertPersonalChallenge(PersonalChallenge challenge) {
        return personalChallengeMapper.insertPersonalChallenge(challenge);
    }

    // 에너지 종류 목록 조회
    public ArrayList<EnergyType> selectEnergyTypeList() {
        return personalChallengeMapper.selectEnergyTypeList();
    }

    // 개인 챌린지 상세 조회
    public PersonalChallenge selectPersonalChallenge(int personalChallengeNo, int memberNo) {
        return personalChallengeMapper.selectPersonalChallenge(personalChallengeNo, memberNo);
    }

    // 개인 챌린지 수정
    public int updatePersonalChallenge(PersonalChallenge challenge) {
        return personalChallengeMapper.updatePersonalChallenge(challenge);
    }

    // 개인 챌린지 삭제
    public int deletePersonalChallenge(int personalChallengeNo, int memberNo) {
        return personalChallengeMapper.deletePersonalChallenge(personalChallengeNo, memberNo);
    }
}
