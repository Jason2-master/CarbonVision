package kh.carbonvision.ranking.mapper;

import java.util.ArrayList;

import org.apache.ibatis.annotations.Mapper;

import kh.carbonvision.ranking.model.Ranking;

@Mapper
public interface RankingMapper {

    ArrayList<Ranking> selectRankingList();

}