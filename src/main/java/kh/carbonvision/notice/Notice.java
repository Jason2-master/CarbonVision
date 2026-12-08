package kh.carbonvision.notice;

import java.sql.Date;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Notice {

	private long noticeNo;
	private String title;
	private String content;
	private Date regDate;
	private int memberNo; 

}