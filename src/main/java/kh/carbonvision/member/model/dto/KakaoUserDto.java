package kh.carbonvision.member.model.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
public class KakaoUserDto {
    private Long id;                    // 자동 제공되는 카카오 고유 회원번호 (MEMBER_ID 조합용)
    private String connected_at;
    private KakaoAccount kakao_account;

    @Getter
    @Setter
    @ToString
    @NoArgsConstructor
    public static class KakaoAccount {
        private String email;           // 필수 동의 (account_email)
        private Profile profile;
    }

    @Getter
    @Setter
    @ToString
    @NoArgsConstructor
    public static class Profile {
        private String nickname;          // 필수 동의 (profile_nickname)
        private String profile_image_url; // 선택 동의 (profile_image, 미동의 시 null)
    }
}
