package kh.carbonvision.admin.model.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PendingReportDto {
    private long reportNo;
    private int memberNo;
    private String reporterNickname;
    private String reportReason;
    private String targetType;
    private long targetNo;
    private String createdAt;
}