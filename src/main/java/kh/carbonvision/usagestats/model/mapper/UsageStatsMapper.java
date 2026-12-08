package kh.carbonvision.usagestats.model.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import kh.carbonvision.usagestats.model.vo.UsageStatsVO;

@Mapper
public interface UsageStatsMapper {

    Integer lockMember(@Param("memberNo") Long memberNo);

    List<UsageStatsVO> selectMonthlyUsageByYear(
            @Param("memberNo") Long memberNo,
            @Param("year") String year
    );

    List<UsageStatsVO> selectCompletedAnalyses(@Param("memberNo") Long memberNo);

    int countUsagePointHistory(
            @Param("memberNo") Long memberNo,
            @Param("pointReason") String pointReason
    );

    int insertUsagePointHistory(
            @Param("memberNo") Long memberNo,
            @Param("pointAmount") int pointAmount,
            @Param("pointReason") String pointReason
    );

    int insertChallengePointHistory(
            @Param("memberNo") Long memberNo,
            @Param("challengePoint") int challengePoint,
            @Param("pointReason") String pointReason
    );

    Integer selectUsagePointSum(@Param("memberNo") Long memberNo);

    Integer selectChallengePointSum(@Param("memberNo") Long memberNo);
}