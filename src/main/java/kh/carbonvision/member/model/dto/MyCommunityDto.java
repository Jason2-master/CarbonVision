package kh.carbonvision.member.model.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MyCommunityDto {
    private long boardNo;
    private String boardTitle;
    private int viewCount;
    private int likeCount;
    private int replyCount;

    private long replyNo;
    private String replyContent;

    private String writerNickname;
    private String createdAt;
}