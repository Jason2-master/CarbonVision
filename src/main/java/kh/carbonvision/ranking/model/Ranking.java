package kh.carbonvision.ranking.model;

public class Ranking {
	private int ranking;
    private int memberNo;
    private String nickname;
    private int totalPoint;
    private String tier;
	public int getRanking() {
		return ranking;
	}
	public void setRanking(int ranking) {
		this.ranking = ranking;
	}
	public int getMemberNo() {
		return memberNo;
	}
	public void setMemberNo(int memberNo) {
		this.memberNo = memberNo;
	}
	public String getNickname() {
		return nickname;
	}
	public void setNickname(String nickname) {
		this.nickname = nickname;
	}
	public int getTotalPoint() {
		return totalPoint;
	}
	public String getTier() {
		return tier;
	}
	public void setTier(String tier) {
		this.tier = tier;
	}
	public void setTotalPoint(int totalPoint) {
		this.totalPoint = totalPoint;
	}
    
    
}
