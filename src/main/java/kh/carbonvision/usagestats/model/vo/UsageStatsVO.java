package kh.carbonvision.usagestats.model.vo;

import lombok.Data;

@Data
public class UsageStatsVO {
    private Long analysisNo;
    private Long memberNo;
    private String usageYm;
    private Integer energyTypeNo;
    private String energyName;
    private Double usageAmount;
    private Integer pointAmount;
}