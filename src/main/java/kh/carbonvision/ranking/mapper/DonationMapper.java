package kh.carbonvision.ranking.mapper;

import java.util.ArrayList;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import kh.carbonvision.ranking.model.Donation;
import kh.carbonvision.ranking.model.DonationHistory;
import kh.carbonvision.ranking.model.DonationTarget;

@Mapper
public interface DonationMapper {

    ArrayList<DonationTarget> selectTargetList();

    ArrayList<Donation> selectDonationList(@Param("season") int season);

    /** 기부 확정(DONE)된 내역 전체 (최근 시즌부터) */
    ArrayList<DonationHistory> selectHistoryList();

    int insertDonationIfAbsent(@Param("memberNo") int memberNo, @Param("season") int season,
            @Param("ranking") int ranking, @Param("amount") int amount);

    int updateTarget(@Param("memberNo") int memberNo, @Param("season") int season,
            @Param("targetNo") int targetNo);

    int updateConsent(@Param("memberNo") int memberNo, @Param("season") int season,
            @Param("consentYn") String consentYn, @Param("promoYn") String promoYn);

    int resetConsent(@Param("memberNo") int memberNo, @Param("season") int season);

    /** 동의 철회: 마감·확정 뒤에도 가능 (Y -> N) */
    int withdrawConsent(@Param("memberNo") int memberNo, @Param("season") int season);

    /** 관리자 기부 확정: 실제 기부처명을 저장하고 DONE 으로 바꿈 */
    int confirmDonation(@Param("memberNo") int memberNo, @Param("season") int season,
            @Param("donatedName") String donatedName);

    /** 관리자 확정 수정: 확정(DONE)된 건의 기부처명만 고침 */
    int updateDonatedName(@Param("memberNo") int memberNo, @Param("season") int season,
            @Param("donatedName") String donatedName);
}