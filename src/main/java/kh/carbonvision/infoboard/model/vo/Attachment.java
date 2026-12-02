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
public class Attachment {
    private int fileNo;
    private String refCategory;
    private int refNo;
    private String originalName;
    private String changeName;
    private String filePath;
    private Date uploadDate;
    private String fileStatus;
}