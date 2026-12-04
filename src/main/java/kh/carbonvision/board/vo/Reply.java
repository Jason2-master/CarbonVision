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
public class Reply {
	private long replyNo;
	private long boardNo;
	private int memberNo;
	private String replyContent;
	private String createdAt;
	private Date updateAt;
	private String replyStatus;

	private String writerNickname;
	
	private String writerTier;
	
	private String boardTitle;
	private String boardStatus;
	private String allowComment;
}

