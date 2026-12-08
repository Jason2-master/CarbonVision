package kh.carbonvision.board.vo;

import lombok.Data;

@Data
public class Report {
	private long reportNo;
	private int memberNo;
	private String reportReason;
	private String reportContent;
	private String reportStatus;
	private String targetType;
	private long targetNo;
	private String createdAt;
	
	private String reporterNickname;
	private int targetMemberNo;
	private String targetNickname;
	private String targetContent;
	private String targetStatus;
	private long boardNoForLink;
	private int replyPage;
}

