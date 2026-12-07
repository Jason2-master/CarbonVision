package kh.carbonvision.board.vo;

import lombok.Data;

@Data
public class Sanction {
	private long sanctionNo;
	private long reportNo;
	private int memberNo;
	private String sanctionType;
	private String sanctionReason;
	private String startAt;
	private String endAt;
	private String createdAt;

	private String memberNickname;
	private String memberId;
	private boolean active;
	
	private String email;
	private String memberStatus;
	private String memberRole;
	private String enrollDate;
	private String suspendEndDate;
	private int warningCount;
}