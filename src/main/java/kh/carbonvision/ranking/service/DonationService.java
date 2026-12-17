package kh.carbonvision.ranking.service;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kh.carbonvision.member.model.vo.Member;
import kh.carbonvision.ranking.model.Ranking;

@Service
public class DonationService {

    private static final int FIRST_SEASON = 2025;

    @Autowired
    private RankingService rankingService;

    public int prevSeason() {
        return Math.max(FIRST_SEASON, Year.now().getValue() - 1);
    }

    public List<Ranking> winners() {
        List<Ranking> result = new ArrayList<>();
        for (Ranking r : rankingService.selectRankingList("SEASON", prevSeason())) {
            if (r.getRanking() <= 3 && r.getTotalPoint() > 0) {
                result.add(r);
            }
        }
        return result;
    }

    public int myRank(int memberNo) {
        if (memberNo <= 0) {
            return 0;
        }
        for (Ranking r : winners()) {
            if (r.getMemberNo() == memberNo) {
                return r.getRanking();
            }
        }
        return 0;
    }

    public String seedJsonFor(Member loginUser) {
        return seedJson(loginUser == null ? 0 : loginUser.getMemberNo());
    }

    public String seedJson(int memberNo) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"season\":").append(prevSeason());
        sb.append(",\"myNo\":").append(Math.max(memberNo, 0));
        sb.append(",\"myRank\":").append(myRank(memberNo));
        sb.append(",\"winners\":[");
        boolean first = true;
        for (Ranking r : winners()) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            sb.append("{\"rank\":").append(r.getRanking());
            sb.append(",\"no\":").append(r.getMemberNo());
            sb.append(",\"nick\":").append(quote(r.getNickname()));
            sb.append('}');
        }
        sb.append("]}");
        return sb.toString();
    }

    private static String quote(String s) {
        StringBuilder sb = new StringBuilder("\"");
        if (s != null) {
            for (char c : s.toCharArray()) {
                switch (c) {
                    case '"': sb.append("\\\""); break;
                    case '\\': sb.append("\\\\"); break;
                    case '<': sb.append("\\u003c"); break;
                    case '>': sb.append("\\u003e"); break;
                    case '&': sb.append("\\u0026"); break;
                    case '\u2028': sb.append("\\u2028"); break;
                    case '\u2029': sb.append("\\u2029"); break;
                    default:
                        if (c < 0x20) {
                            sb.append(String.format("\\u%04x", (int) c));
                        } else {
                            sb.append(c);
                        }
                }
            }
        }
        return sb.append('"').toString();
    }
}