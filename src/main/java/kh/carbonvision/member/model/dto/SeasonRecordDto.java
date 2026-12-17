package kh.carbonvision.member.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SeasonRecordDto {
    // DB 조회 매핑 필드
    private int seasonYear;        // 시즌 연도 (예: 2026)
    private long totalPoint;       // 해당 연도 누적 포인트
    private Integer ranking;       // DENSE_RANK 기준 연도별 순위 (내역 없으면 null)
    private int sameRankCount;     // 동일 포인트 인원 수 (2명 이상이면 공동순위)
    private int orderNo;           // 백분위 계산용 순번 (포인트 DESC, 회원번호 ASC)
    private int totalMembers;      // 해당 연도 포인트 적립 이력이 있는 전체 회원 수

    // Service 계산 필드
    private boolean currentSeason; // 현재 진행 중 연도 여부
    private boolean tied;          // 공동순위 여부
    private String tier;           // 에코 티어 키 (MASTER, FOREST, TREE, FLOWER, SPROUT, SEED)
    private boolean donationTarget;// 기부 대상(1~3위) 여부
    private String donationStatus; // PENDING(진행 중/기부 대기), COMPLETED(기부 완료), NONE(미대상)
    private long donationAmount;   // 기부 금액 (1pt = 1원, 종료된 1~3위만 반영)
    private String note;           // 비고 문구
}