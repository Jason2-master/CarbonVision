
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

    

}
