package kh.carbonvision.carbonstats;

import lombok.Data;

@Data
public class CarbonStats {
    private Long memberNo;
    private String usageYm;
    private Integer energyTypeNo;
    private Double usageAmount;
    private String regDate;
}