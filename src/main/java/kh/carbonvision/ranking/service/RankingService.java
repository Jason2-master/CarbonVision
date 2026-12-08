package kh.carbonvision.ranking.service;

import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kh.carbonvision.ranking.mapper.RankingMapper;
import kh.carbonvision.ranking.model.Ranking;

@Service
public class RankingService {

    @Autowired
    private RankingMapper rankingMapper;

    public ArrayList<Ranking> selectRankingList(String period) {

        return rankingMapper.selectRankingList(period);

    }
    public long getTotalIssuedPoint() {
        return rankingMapper.selectTotalIssuedPoint();
    }
}
