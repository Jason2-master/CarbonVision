package kh.carbonvision.billanalysis.dto;

import lombok.Data;

@Data
public class BillAnalysisDto {
    private String energyType;   // "ELECTRICITY", "WATER", "GAS" 또는 "전기", "수도", "도시가스"
    private String billingMonth; // "YYYY-MM"
    private Double usageAmount;  // 이번 달 사용량
    private String unit;         // "kWh", "㎥", "MJ"
}