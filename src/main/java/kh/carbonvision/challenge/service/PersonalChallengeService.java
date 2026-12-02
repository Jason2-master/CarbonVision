package kh.carbonvision.challenge.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kh.carbonvision.challenge.mapper.PersonalChallengeMapper;
import kh.carbonvision.challenge.model.EnergyType;
import kh.carbonvision.challenge.model.PersonalChallenge;

@Service
public class PersonalChallengeService {

    private static final int SUCCESS_POINT = 1000;

    private static final BigDecimal AMOUNT_LIMIT = new BigDecimal("999.99");

    private static final int[][] MONTHLY_AVERAGE = {
            {255, 235, 225, 215, 220, 245, 295, 310, 240, 215, 230, 255},
            {14, 13, 14, 14, 14, 15, 15, 15, 14, 14, 14, 14},
            {92, 82, 62, 38, 20, 13, 11, 11, 17, 34, 62, 88}
    };

    private static final String[] ENERGY_NAME = {"전기", "수도", "가스"};

    @Autowired
    private PersonalChallengeMapper personalChallengeMapper;

    @Transactional
    public void judgeChallenges(int memberNo) {
        for (PersonalChallenge challenge : personalChallengeMapper.selectPersonalChallengeList(memberNo)) {
            judge(challenge);
        }
    }

    private void judge(PersonalChallenge challenge) {
        int type = challenge.getEnergyTypeNo();

        if (!"PROGRESS".equals(challenge.getStatus())
                || !"%".equals(challenge.getTargetUnit().trim())
                || type < 1 || type > MONTHLY_AVERAGE.length) {
            return;
        }

        YearMonth month = toYearMonth(challenge.getStartDate());

        if (!month.equals(toYearMonth(challenge.getEndDate()))) {
            return;
        }

        BigDecimal usage = personalChallengeMapper.selectBillUsage(
                challenge.getMemberNo(), type, month.toString());

        if (usage == null) {
            return;
        }

        BigDecimal average = BigDecimal.valueOf(MONTHLY_AVERAGE[type - 1][month.getMonthValue() - 1]);
        BigDecimal saved = average.subtract(usage);
        BigDecimal savedTimes100 = saved.multiply(BigDecimal.valueOf(100));

        boolean success = savedTimes100.compareTo(challenge.getTargetValue().multiply(average)) >= 0;

        challenge.setStatus(success ? "SUCCESS" : "FAIL");
        challenge.setAchievedValue(savedTimes100.divide(average, 2, RoundingMode.FLOOR));
        challenge.setAchievedAmount(saved.max(AMOUNT_LIMIT.negate()).min(AMOUNT_LIMIT));

        int updated = personalChallengeMapper.updateChallengeResult(challenge);

        if (updated == 1 && success) {
            String reason = "[개인챌린지 " + month + " " + ENERGY_NAME[type - 1] + "] 성공 보상";

            if (personalChallengeMapper.countChallengePoint(challenge.getMemberNo(), reason) == 0) {
                personalChallengeMapper.insertChallengePoint(
                        challenge.getMemberNo(), SUCCESS_POINT, reason);
            }
        }
    }

    private YearMonth toYearMonth(java.util.Date date) {
        return YearMonth.from(new java.sql.Date(date.getTime()).toLocalDate());
    }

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
