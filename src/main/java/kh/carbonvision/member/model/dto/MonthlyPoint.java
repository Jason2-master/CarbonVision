package kh.carbonvision.member.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyPoint {
    private String yearMonth;  // YYYY-MM (예: 2026-12)
    private long totalPoint;   // 해당 월 합계 포인트
}