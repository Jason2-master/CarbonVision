package kh.carbonvision.member.model.vo;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class MemberAgreement {
	private int memberNo;
	private String termsAgree;
	private String privacyAgree;
	private String thirdPartyAgree;
	private String marketingAgree;
	private String over14Agree;
}
