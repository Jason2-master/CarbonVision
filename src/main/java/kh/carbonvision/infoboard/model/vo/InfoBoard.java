package kh.carbonvision.infoboard.model.vo;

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
public class InfoBoard {
    private int resourceNo;
    private int viewCount;
    private String title;
    private String content;
    private Date regDate;
    private int memberNo;
    private String category;
    private String fileName;
    private boolean hasFile;
}