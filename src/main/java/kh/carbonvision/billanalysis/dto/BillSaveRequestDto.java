package kh.carbonvision.billanalysis.dto;

import lombok.Data;

@Data
public class BillSaveRequestDto {
    private Integer memberNo;
    private Integer energyTypeNo;
    private String usageYm;
    private Double usageAmount;
    private Integer points;
}