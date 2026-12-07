package kh.carbonvision.challenge.model;

import java.math.BigDecimal;

public class ChallengeParticipation {

    private int energyTypeNo;
    private BigDecimal targetValue;
    private int joinCount;
    private int successCount;
    private int failCount;

    public int getEnergyTypeNo() {
        return energyTypeNo;
    }

    public void setEnergyTypeNo(int energyTypeNo) {
        this.energyTypeNo = energyTypeNo;
    }

    public BigDecimal getTargetValue() {
        return targetValue;
    }

    public void setTargetValue(BigDecimal targetValue) {
        this.targetValue = targetValue;
    }

    public int getJoinCount() {
        return joinCount;
    }

    public void setJoinCount(int joinCount) {
        this.joinCount = joinCount;
    }

    public int getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(int successCount) {
        this.successCount = successCount;
    }

    public int getFailCount() {
        return failCount;
    }

    public void setFailCount(int failCount) {
        this.failCount = failCount;
    }

    public int getProgressCount() {
        return joinCount - successCount - failCount;
    }

    public String getSuccessRateText() {
        int finished = successCount + failCount;

        if (finished == 0) {
            return "-";
        }

        return (successCount * 100 / finished) + "%";
    }
}
