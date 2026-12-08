package kh.carbonvision.faq;

import java.sql.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Faq {

    private long faqNo;
    private String question;
    private String answer;
    private Date regDate;
    private int memberNo;

}