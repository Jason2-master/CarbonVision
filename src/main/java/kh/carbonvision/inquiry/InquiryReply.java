package kh.carbonvision.inquiry;

import java.sql.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InquiryReply {
    private long replyNo;
    private String content;
    private Date regDate;
    private int memberNo;
    private long inquiryNo;
}