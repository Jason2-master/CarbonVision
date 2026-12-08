package kh.carbonvision.challenge.model;

import java.math.BigDecimal;

public class ChallengeDetail {

    private PersonalChallenge challenge;
    private String baselineName;
    private BigDecimal baseline;
    private BigDecimal targetUsage;
    private BigDecimal usage;
    private Integer achievementRate;

    public PersonalChallenge getChallenge() {
        return challenge;
    }

    public void setChallenge(PersonalChallenge challenge) {
        this.challenge = challenge;
    }

    public String getBaselineName() {
        return baselineName;
    }

    public void setBaselineName(String baselineName) {
        this.baselineName = baselineName;
    }

    public BigDecimal getBaseline() {
        return baseline;
    }

    public void setBaseline(BigDecimal baseline) {
        this.baseline = baseline;
    }

    public BigDecimal getTargetUsage() {
        return targetUsage;
    }

    public void setTargetUsage(BigDecimal targetUsage) {
        this.targetUsage = targetUsage;
    }

    public BigDecimal getUsage() {
        return usage;
    }

    public void setUsage(BigDecimal usage) {
        this.usage = usage;
    }

    public Integer getAchievementRate() {
        return achievementRate;
    }

    public void setAchievementRate(Integer achievementRate) {
        this.achievementRate = achievementRate;
    }

    public String getBaselineText() {
        return toText(baseline);
    }

    public String getTargetUsageText() {
        return targetUsage == null ? "-" : toText(targetUsage) + " 이하";
    }

    public String getUsageText() {
        return toText(usage);
    }

    private String toText(BigDecimal value) {
        if (value == null) {
            return "-";
        }
        return value.stripTrailingZeros().toPlainString() + challenge.getUsageUnit();
    }
}
