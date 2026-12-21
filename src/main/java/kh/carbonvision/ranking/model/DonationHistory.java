package kh.carbonvision.ranking.model;

/** 기부 확정된 내역 한 줄 (나눔 페이지 기부 내역) */
public class DonationHistory {
    private int season;
    private int ranking;
    private int donationAmount;
    private String consentYn;
    private String donatedName;
    private String nickname;

    public int getSeason() { return season; }
    public void setSeason(int season) { this.season = season; }
    public int getRanking() { return ranking; }
    public void setRanking(int ranking) { this.ranking = ranking; }
    public int getDonationAmount() { return donationAmount; }
    public void setDonationAmount(int donationAmount) { this.donationAmount = donationAmount; }
    public String getConsentYn() { return consentYn; }
    public void setConsentYn(String consentYn) { this.consentYn = consentYn; }
    public String getDonatedName() { return donatedName; }
    public void setDonatedName(String donatedName) { this.donatedName = donatedName; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
}