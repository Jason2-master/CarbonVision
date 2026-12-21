package kh.carbonvision.ranking.model;

public class Donation {
    private int donationNo;
    private int memberNo;
    private Integer targetNo;
    private int season;
    private int ranking;
    private int donationAmount;
    private String consentYn;
    private String promoYn;
    private String donationStatus;
    private String donatedName;

    public int getDonationNo() { return donationNo; }
    public void setDonationNo(int donationNo) { this.donationNo = donationNo; }
    public int getMemberNo() { return memberNo; }
    public void setMemberNo(int memberNo) { this.memberNo = memberNo; }
    public Integer getTargetNo() { return targetNo; }
    public void setTargetNo(Integer targetNo) { this.targetNo = targetNo; }
    public int getSeason() { return season; }
    public void setSeason(int season) { this.season = season; }
    public int getRanking() { return ranking; }
    public void setRanking(int ranking) { this.ranking = ranking; }
    public int getDonationAmount() { return donationAmount; }
    public void setDonationAmount(int donationAmount) { this.donationAmount = donationAmount; }
    public String getConsentYn() { return consentYn; }
    public void setConsentYn(String consentYn) { this.consentYn = consentYn; }
    public String getPromoYn() { return promoYn; }
    public void setPromoYn(String promoYn) { this.promoYn = promoYn; }
    public String getDonationStatus() { return donationStatus; }
    public void setDonationStatus(String donationStatus) { this.donationStatus = donationStatus; }
    public String getDonatedName() { return donatedName; }
    public void setDonatedName(String donatedName) { this.donatedName = donatedName; }
}