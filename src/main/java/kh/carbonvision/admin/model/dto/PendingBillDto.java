package kh.carbonvision.admin.model.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PendingBillDto {
    private int analysisNo;
    private int memberNo;
    private String nickname;
    private String energyName;
    private String usageYm;
    private String regDate;
}