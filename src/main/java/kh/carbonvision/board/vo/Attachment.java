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
public class Attachment {
	private long fileNo;
	private String refCategory;
	private long refNo;
	private String originalName;
	private String changeName;
	private String filePath;
	private Date uploadDate;
	private String fileStatus;
	
	public boolean isImage() {
		if (originalName == null) return false;
		String lower = originalName.toLowerCase();
		return lower.endsWith(".jpg") || lower.endsWith(".jpeg")
			|| lower.endsWith(".png") || lower.endsWith(".gif") || lower.endsWith(".webp");
	}
}