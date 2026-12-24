package kh.carbonvision.challenge.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kh.carbonvision.challenge.mapper.PersonalChallengeMapper;
import kh.carbonvision.challenge.model.ChallengeDetail;
import kh.carbonvision.challenge.model.ChallengeParticipation;
import kh.carbonvision.challenge.model.EnergyType;
import kh.carbonvision.challenge.model.PersonalChallenge;

@Service
public class PersonalChallengeService {

    private static final BigDecimal AMOUNT_LIMIT = new BigDecimal("999.99");

    private static final int[][] MONTHLY_AVERAGE = {
            {255, 235, 225, 215, 220, 245, 295, 310, 240, 215, 230, 255},
            {14, 13, 14, 14, 14, 15, 15, 15, 14, 14, 14, 14},
            {92, 82, 62, 38, 20, 13, 11, 11, 17, 34, 62, 88}
    };

    private static final String[] ENERGY_NAME = {"전기", "수도", "가스"};

    private static final int[] PRESET_TARGET = {5, 10, 20};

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

        BigDecimal baseline = selectBaseline(challenge.getMemberNo(), type, month);
        BigDecimal saved = baseline.subtract(usage);
        BigDecimal savedTimes100 = saved.multiply(BigDecimal.valueOf(100));

        boolean success = savedTimes100.compareTo(challenge.getTargetValue().multiply(baseline)) >= 0;

        challenge.setStatus(success ? "SUCCESS" : "FAIL");
        challenge.setAchievedValue(savedTimes100.divide(baseline, 2, RoundingMode.FLOOR)
                .max(AMOUNT_LIMIT.negate()).min(AMOUNT_LIMIT));
        challenge.setAchievedAmount(saved.max(AMOUNT_LIMIT.negate()).min(AMOUNT_LIMIT));

        int updated = personalChallengeMapper.updateChallengeResult(challenge);

        if (updated == 1 && challenge.getEarnedPoint() > 0) {
            String reason = "[개인챌린지 " + month + " " + ENERGY_NAME[type - 1] + "] 달성 보상";

            int point = challenge.getEarnedPoint()
                    - personalChallengeMapper.selectChallengePointSum(challenge.getMemberNo(), reason);

            if (point > 0) {
                personalChallengeMapper.insertChallengePoint(
                        challenge.getMemberNo(), point, reason);
            }
        }
    }

    private BigDecimal selectLastYearUsage(int memberNo, int type, YearMonth month) {
        BigDecimal usage = personalChallengeMapper.selectBillUsage(
                memberNo, type, month.minusYears(1).toString());

        return usage != null && usage.signum() > 0 ? usage : null;
    }

    private BigDecimal selectBaseline(int memberNo, int type, YearMonth month) {
        BigDecimal lastYearUsage = selectLastYearUsage(memberNo, type, month);

        if (lastYearUsage != null) {
            return lastYearUsage;
        }

        return BigDecimal.valueOf(MONTHLY_AVERAGE[type - 1][month.getMonthValue() - 1]);
    }

    public ChallengeDetail selectChallengeDetail(int personalChallengeNo, int memberNo) {
        PersonalChallenge challenge =
                personalChallengeMapper.selectPersonalChallenge(personalChallengeNo, memberNo);

        if (challenge == null) {
            return null;
        }

        ChallengeDetail detail = new ChallengeDetail();
        detail.setChallenge(challenge);

        int type = challenge.getEnergyTypeNo();
        String unit = challenge.getTargetUnit() == null ? "" : challenge.getTargetUnit().trim();
        YearMonth month = toYearMonth(challenge.getStartDate());

        if (!"%".equals(unit) || type < 1 || type > MONTHLY_AVERAGE.length
                || !month.equals(toYearMonth(challenge.getEndDate()))) {
            return detail;
        }

        BigDecimal lastYearUsage = selectLastYearUsage(memberNo, type, month);
        BigDecimal baseline = selectBaseline(memberNo, type, month);

        detail.setBaselineName(lastYearUsage != null ? "작년 같은 달 사용량" : "월 평균 사용량");
        detail.setBaseline(baseline);
        detail.setTargetUsage(baseline
                .multiply(BigDecimal.valueOf(100).subtract(challenge.getTargetValue()))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.CEILING));

        if (!"PROGRESS".equals(challenge.getStatus())) {
            detail.setUsage(personalChallengeMapper.selectBillUsage(memberNo, type, month.toString()));

            if (challenge.getAchievedValue() != null && challenge.getTargetValue().signum() > 0) {
                int rate = challenge.getAchievedValue()
                        .multiply(BigDecimal.valueOf(100))
                        .divide(challenge.getTargetValue(), 0, RoundingMode.FLOOR)
                        .intValue();
                detail.setAchievementRate(Math.max(0, Math.min(100, rate)));
            }
        }

        return detail;
    }

    public ArrayList<PersonalChallenge> selectPresetList() {
        ArrayList<PersonalChallenge> presetList = new ArrayList<>();

        for (int type = 1; type <= ENERGY_NAME.length; type++) {
            for (int target : PRESET_TARGET) {
                PersonalChallenge preset = new PersonalChallenge();
                preset.setEnergyTypeNo(type);
                preset.setTargetValue(BigDecimal.valueOf(target));
                preset.setTargetUnit("%");
                preset.setChallengeName(ENERGY_NAME[type - 1] + " " + target + "% 줄이기");
                presetList.add(preset);
            }
        }

        return presetList;
    }

    public ArrayList<PersonalChallenge> selectPresetList(String month) {
        ArrayList<PersonalChallenge> presetList = selectPresetList();

        String targetMonth;

        try {
            targetMonth = YearMonth.parse(month).toString();
        } catch (DateTimeParseException e) {
            targetMonth = YearMonth.now().toString();
        }

        ArrayList<ChallengeParticipation> participationList =
                personalChallengeMapper.selectParticipationList(targetMonth);

        for (PersonalChallenge preset : presetList) {
            ChallengeParticipation found = new ChallengeParticipation();

            for (ChallengeParticipation participation : participationList) {
                if (participation.getEnergyTypeNo() == preset.getEnergyTypeNo()
                        && participation.getTargetValue().compareTo(preset.getTargetValue()) == 0) {
                    found = participation;
                    break;
                }
            }

            preset.setParticipation(found);
        }

        return presetList;
    }

    public PersonalChallenge createChallenge(String presetKey, String month) {
        YearMonth yearMonth;

        try {
            yearMonth = YearMonth.parse(month);
        } catch (DateTimeParseException e) {
            return null;
        }

        for (PersonalChallenge preset : selectPresetList()) {
            if ((preset.getEnergyTypeNo() + "_" + preset.getTargetValue()).equals(presetKey)) {
                preset.setStartDate(java.sql.Date.valueOf(yearMonth.atDay(1)));
                preset.setEndDate(java.sql.Date.valueOf(yearMonth.atEndOfMonth()));
                return preset;
            }
        }

        return null;
    }

    public String checkChallenge(PersonalChallenge challenge) {
        YearMonth month = toYearMonth(challenge.getStartDate());

        if (month.isBefore(YearMonth.now())) {
            return "지난달 챌린지에는 참여할 수 없습니다.";
        }

        if (personalChallengeMapper.selectBillUsage(
                challenge.getMemberNo(), challenge.getEnergyTypeNo(), month.toString()) != null) {
            return "이미 고지서가 등록된 달은 참여할 수 없습니다. 다음 달에 도전해 주세요.";
        }

        for (PersonalChallenge other : personalChallengeMapper.selectPersonalChallengeList(challenge.getMemberNo())) {
            if (other.getPersonalChallengeNo() != challenge.getPersonalChallengeNo()
                    && other.getEnergyTypeNo() == challenge.getEnergyTypeNo()
                    && toYearMonth(other.getStartDate()).equals(month)) {
                return "그 달에는 이미 " + ENERGY_NAME[challenge.getEnergyTypeNo() - 1] + " 챌린지에 참여 중입니다.";
            }
        }

        return null;
    }

    private YearMonth toYearMonth(java.util.Date date) {
        return YearMonth.from(new java.sql.Date(date.getTime()).toLocalDate());
    }

    // 회원별 개인 챌린지 목록 조회
    public ArrayList<PersonalChallenge> selectPersonalChallengeList(int memberNo) {
        return personalChallengeMapper.selectPersonalChallengeList(memberNo);
    }

    // 선택한 달에 이미 참여한 챌린지 (에너지 번호별)
    public Map<Integer, PersonalChallenge> selectJoinedChallenges(int memberNo, String month) {
        Map<Integer, PersonalChallenge> joined = new HashMap<>();

        for (PersonalChallenge challenge : selectPersonalChallengeList(memberNo)) {
            if (toYearMonth(challenge.getStartDate()).toString().equals(month)) {
                joined.put(challenge.getEnergyTypeNo(), challenge);
            }
        }

        return joined;
    }

    // 선택한 달에 고지서가 이미 등록된 에너지 번호 (화면에서 참여 버튼을 막을 때 사용)
    public Set<Integer> selectBilledTypes(int memberNo, String month) {
        Set<Integer> billed = new HashSet<>();

        for (int type = 1; type <= ENERGY_NAME.length; type++) {
            if (personalChallengeMapper.selectBillUsage(memberNo, type, month) != null) {
                billed.add(type);
            }
        }

        return billed;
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
