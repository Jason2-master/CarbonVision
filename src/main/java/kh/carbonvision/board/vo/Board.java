package kh.carbonvision.board.vo;

import java.sql.Date;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Board {
	private long boardNo;
	private int memberNo;
	private String boardTitle;
	private String boardContent;
	private int viewCount;
	private String isNotice;
	private Date createdAt;
	private Date updateAt;
	private String boardStatus;
	private String allowComment;
	private int categoryNo;

	private String writerNickname;
	private String writerTier;
	
	private int likeCount;
	
	private int replyCount;
}