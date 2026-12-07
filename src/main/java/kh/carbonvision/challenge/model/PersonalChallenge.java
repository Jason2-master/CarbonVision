
package kh.carbonvision.challenge.model;

import java.math.BigDecimal;
import java.util.Date;

import org.springframework.format.annotation.DateTimeFormat;

public class PersonalChallenge {

    private int personalChallengeNo;
    private String challengeName;
    private BigDecimal targetValue;
    private String targetUnit;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date startDate;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date endDate;

    private BigDecimal achievedValue;
    private BigDecimal achievedAmount;
    private String status;
    private int memberNo;
    private int energyTypeNo;
    private ChallengeParticipation participation;

    
	public int getRewardPoint() {
		if (targetValue == null) {
			return 0;
		}
		if (targetValue.compareTo(BigDecimal.valueOf(20)) >= 0) {
			return 10000;
		}
		if (targetValue.compareTo(BigDecimal.valueOf(10)) >= 0) {
			return 5000;
		}
		if (targetValue.compareTo(BigDecimal.valueOf(5)) >= 0) {
			return 3000;
		}
		return 0;
	}
	public int getEarnedPoint() {
		if ("PROGRESS".equals(status) || achievedValue == null || targetValue == null
				|| achievedValue.signum() <= 0 || targetValue.signum() <= 0) {
			return 0;
		}
		if (achievedValue.compareTo(targetValue) >= 0) {
			return getRewardPoint();
		}
		return BigDecimal.valueOf(getRewardPoint())
				.multiply(achievedValue)
				.divide(targetValue, 0, java.math.RoundingMode.FLOOR)
				.intValue();
	}
	public String getEarnedPointText() {
		if ("PROGRESS".equals(status)) {
			return "-";
		}
		return String.format("%,dP", getEarnedPoint());
	}
	public String getDifficulty() {
		switch (getRewardPoint()) {
			case 10000: return "어려움";
			case 5000: return "보통";
			case 3000: return "쉬움";
			default: return "-";
		}
	}
	public String getAchievedValueText() {
		return toResultText(achievedValue, "%");
	}
	public String getAchievedAmountText() {
		return toResultText(achievedAmount, getUsageUnit());
	}
	public String getUsageUnit() {
		return energyTypeNo == 1 ? "kWh" : "㎥";
	}
	private String toResultText(BigDecimal value, String unit) {
		if (value == null || "PROGRESS".equals(status)) {
			return "-";
		}
		String text = value.abs().stripTrailingZeros().toPlainString() + unit;
		return value.signum() < 0 ? text + " 증가" : text;
	}
	public int getPersonalChallengeNo() {
		return personalChallengeNo;
	}
	public void setPersonalChallengeNo(int personalChallengeNo) {
		this.personalChallengeNo = personalChallengeNo;
	}
	public String getChallengeName() {
		return challengeName;
	}
	public void setChallengeName(String challengeName) {
		this.challengeName = challengeName;
	}
	public BigDecimal getTargetValue() {
		return targetValue;
	}
	public void setTargetValue(BigDecimal targetValue) {
		this.targetValue = targetValue;
	}
	public String getTargetUnit() {
		return targetUnit;
	}
	public void setTargetUnit(String targetUnit) {
		this.targetUnit = targetUnit;
	}
	public Date getStartDate() {
		return startDate;
	}
	public void setStartDate(Date startDate) {
		this.startDate = startDate;
	}
	public Date getEndDate() {
		return endDate;
	}
	public void setEndDate(Date endDate) {
		this.endDate = endDate;
	}
	public BigDecimal getAchievedValue() {
		return achievedValue;
	}
	public void setAchievedValue(BigDecimal achievedValue) {
		this.achievedValue = achievedValue;
	}
	public BigDecimal getAchievedAmount() {
		return achievedAmount;
	}
	public void setAchievedAmount(BigDecimal achievedAmount) {
		this.achievedAmount = achievedAmount;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public int getMemberNo() {
		return memberNo;
	}
	public void setMemberNo(int memberNo) {
		this.memberNo = memberNo;
	}
	public int getEnergyTypeNo() {
		return energyTypeNo;
	}
	public void setEnergyTypeNo(int energyTypeNo) {
		this.energyTypeNo = energyTypeNo;
	}
	public ChallengeParticipation getParticipation() {
		return participation;
	}
	public void setParticipation(ChallengeParticipation participation) {
		this.participation = participation;
	}

    

}
