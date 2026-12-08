package kh.carbonvision.member.model.vo;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class PointHistory {
    private int pointNo;
    private int memberNo;
    private int pointAmount;     // 고지서 분석 지급 포인트
    private int challengePoint;  // 챌린지 지급 포인트
    private int totalPoint;      // 합계 포인트 (POINT_AMOUNT + CHALLENGE_POINT)
    private String pointReason;  // 지급 사유
    private String pointDate;    // YYYY.MM.DD 포맷 문자열
}
