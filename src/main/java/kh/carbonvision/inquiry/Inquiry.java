package kh.carbonvision.inquiry;

import java.sql.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Inquiry {
    private long inquiryNo;
    private String title;
    private String content;
    private Date regDate;
    private String status;
    private int memberNo;
}