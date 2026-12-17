package kh.carbonvision.ranking.mapper;

import java.util.ArrayList;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import kh.carbonvision.ranking.model.Ranking;

@Mapper
public interface RankingMapper {

    ArrayList<Ranking> selectRankingList(@Param("period") String period);
    ArrayList<Ranking> selectRankingList(@Param("period") String period, @Param("season") Integer season);
    long selectTotalIssuedPoint();
    long selectMemberSeasonPoint(@Param("memberNo") int memberNo, @Param("season") int season);
}
