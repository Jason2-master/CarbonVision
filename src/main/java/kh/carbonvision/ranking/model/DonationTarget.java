package kh.carbonvision.ranking.model;

public class DonationTarget {
    private int targetNo;
    private String targetName;
    private String disasterType;
    private String region;

    public int getTargetNo() { return targetNo; }
    public void setTargetNo(int targetNo) { this.targetNo = targetNo; }
    public String getTargetName() { return targetName; }
    public void setTargetName(String targetName) { this.targetName = targetName; }
    public String getDisasterType() { return disasterType; }
    public void setDisasterType(String disasterType) { this.disasterType = disasterType; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
}