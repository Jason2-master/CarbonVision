package kh.carbonvision.ranking.mapper;

import java.util.ArrayList;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import kh.carbonvision.ranking.model.Donation;
import kh.carbonvision.ranking.model.DonationTarget;

@Mapper
public interface DonationMapper {

    ArrayList<DonationTarget> selectTargetList();

    ArrayList<Donation> selectDonationList(@Param("season") int season);

    int insertDonationIfAbsent(@Param("memberNo") int memberNo, @Param("season") int season,
            @Param("ranking") int ranking, @Param("amount") int amount);

    int updateTarget(@Param("memberNo") int memberNo, @Param("season") int season,
            @Param("targetNo") int targetNo);

    int updateConsent(@Param("memberNo") int memberNo, @Param("season") int season,
            @Param("consentYn") String consentYn, @Param("promoYn") String promoYn);

    int resetConsent(@Param("memberNo") int memberNo, @Param("season") int season);
}