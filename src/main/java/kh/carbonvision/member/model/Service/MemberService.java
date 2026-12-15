package kh.carbonvision.member.model.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kh.carbonvision.member.model.dto.EnergyUsageDto;
import kh.carbonvision.member.model.dto.MonthlyPoint;
import kh.carbonvision.member.model.dto.MyCommunityDto;
import kh.carbonvision.member.model.dto.PageInfo;
import kh.carbonvision.member.model.mapper.MemberMapper;
import kh.carbonvision.member.model.vo.Member;
import kh.carbonvision.member.model.vo.MemberAgreement;
import kh.carbonvision.member.model.vo.PointHistory;
import kh.carbonvision.ranking.mapper.RankingMapper;
import kh.carbonvision.ranking.model.Ranking;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MemberService {
	
	private final MemberMapper mapper;
	private final RankingMapper rankingMapper;

	public Member logIn(Member m) {
		return mapper.logIn(m);
	}

	public int checkDuplicate(HashMap<String, String> map) {
		return mapper.checkDuplicate(map);
	}

	public int checkEmail(String email) {
		return mapper.checkEmail(email);
	}

	public int getTotalMemberCount() {
	    return mapper.getTotalMemberCount();
	}
	
	@Transactional
	public int insertMember(Member m, MemberAgreement ma) {
		int result1 = mapper.insertMember(m);
		if(result1 <= 0) {
			throw new RuntimeException("회원 정보 저장 실패");
		}
		ma.setMemberNo(m.getMemberNo());
		
		int result2 = mapper.insertMemberAgreement(ma);
		if(result2 <= 0) {
			throw new RuntimeException("약관 동의 저장 실패");
		}
		
		return result1 + result2;
	}

	public int withdraw(int memberNo) {
		return mapper.withdraw(memberNo);
	}

	public int editInfo(Member m) {
		return mapper.editInfo(m);
	}

	public Member selectId(String email) {
		return mapper.selectId(email);
	}

	public int resetPwd(Member m) {
		return mapper.resetPwd(m);
	}
	
	public Map<String, Object> selectPointHistoryPage(int memberNo, String startDate, String endDate, int page) {
	    Map<String, Object> params = new HashMap<>();
	    params.put("memberNo", memberNo);
	    params.put("startDate", startDate);
	    params.put("endDate", endDate);

	    int listCount = mapper.selectPointHistoryCount(params);
	    PageInfo pi = PageInfo.of(page, listCount, 7, 5); // 10건 기준 페이징, 페이지 버튼 5개씩 표시

	    List<PointHistory> list = Collections.emptyList();
	    if (listCount > 0) {
	        params.put("startRow", pi.getStartRow());
	        params.put("endRow", pi.getEndRow());
	        list = mapper.selectPointHistoryList(params);
	    }

	    Map<String, Object> result = new HashMap<>();
	    result.put("list", list);
	    result.put("pi", pi);
	    return result;
	}
	
	public Map<String, Object> selectMyPageDashboard(int memberNo) {
	    // 1. 팀원 RankingMapper 재활용 → 본인 랭킹 + 앞뒤 1명 + 개인 누적 포인트 추출
	    List<Ranking> allRankings = rankingMapper.selectRankingList("ALL");
	    Integer myRank = null;
	    long totalPoint = 0L;
	    List<Map<String, Object>> aroundRanking = new ArrayList<>();

	    if (allRankings != null && !allRankings.isEmpty()) {
	        int myIndex = -1;
	        for (int i = 0; i < allRankings.size(); i++) {
	            if (allRankings.get(i).getMemberNo() == memberNo) {
	                myIndex = i;
	                myRank = allRankings.get(i).getRanking();
	                totalPoint = allRankings.get(i).getTotalPoint();
	                break;
	            }
	        }

	        if (myIndex != -1) {
	            int startIdx = Math.max(0, myIndex - 1);
	            int endIdx = Math.min(allRankings.size() - 1, myIndex + 1);

	            for (int i = startIdx; i <= endIdx; i++) {
	                Ranking r = allRankings.get(i);
	                Map<String, Object> row = new HashMap<>();
	                row.put("ranking", r.getRanking());
	                row.put("nickname", r.getNickname());
	                row.put("totalPoint", r.getTotalPoint());
	                row.put("isMe", i == myIndex);
	                aroundRanking.add(row);
	            }
	        }
	    }

	    // 2. 기존 selectPointHistoryList 재활용 → 최근 포인트 획득 5건
	    Map<String, Object> recentParams = new HashMap<>();
	    recentParams.put("memberNo", memberNo);
	    recentParams.put("startRow", 1);
	    recentParams.put("endRow", 5);
	    List<PointHistory> recentPoints = mapper.selectPointHistoryList(recentParams);

	    // 3. 최근 12개월 월별 획득 포인트 (내역 없는 달은 0pt로 채움)
	    List<MonthlyPoint> rawMonthly = mapper.selectMonthlyPointList(memberNo);
	    Map<String, Long> monthlyMap = new HashMap<>();
	    if (rawMonthly != null) {
	        for (MonthlyPoint mp : rawMonthly) {
	            monthlyMap.put(mp.getYearMonth(), mp.getTotalPoint());
	        }
	    }

	    List<MonthlyPoint> monthlyPoints = new ArrayList<>();
	    YearMonth currentYm = YearMonth.now();
	    for (int i = 11; i >= 0; i--) {
	        String ym = currentYm.minusMonths(i).toString();
	        monthlyPoints.add(new MonthlyPoint(ym, monthlyMap.getOrDefault(ym, 0L)));
	    }

	    Map<String, Object> result = new HashMap<>();
	    result.put("totalPoint", totalPoint);
	    result.put("recentPoints", recentPoints != null ? recentPoints : Collections.emptyList());
	    result.put("monthlyPoints", monthlyPoints);
	    result.put("myRank", myRank);
	    result.put("aroundRanking", aroundRanking);
	    return result;
	}
	
	/**
	 * 나의 커뮤니티 활동 조회 (tab: board / reply / like)
	 */
	public Map<String, Object> selectMyCommunity(int memberNo, String tab, int page) {
	    String safeTab = (tab != null) ? tab.trim() : "board";
	    if (!"board".equals(safeTab) && !"reply".equals(safeTab) && !"like".equals(safeTab)) {
	        safeTab = "board";
	    }

	    int boardCount = mapper.selectMyBoardCount(memberNo);
	    int replyCount = mapper.selectMyReplyCount(memberNo);
	    int likeCount = mapper.selectMyLikeCount(memberNo);

	    int totalCount;
	    if ("reply".equals(safeTab)) {
	        totalCount = replyCount;
	    } else if ("like".equals(safeTab)) {
	        totalCount = likeCount;
	    } else {
	        totalCount = boardCount;
	    }

	    int boardLimit = 10;
	    int pageLimit = 5;

	    int maxPage = (int) Math.ceil((double) totalCount / boardLimit);
	    int currentPage = Math.max(1, page);
	    if (maxPage > 0 && currentPage > maxPage) {
	        currentPage = maxPage;
	    }

	    int startPage = (currentPage - 1) / pageLimit * pageLimit + 1;
	    int endPage = Math.min(startPage + pageLimit - 1, maxPage);

	    int startRow = (currentPage - 1) * boardLimit + 1;
	    int endRow = startRow + boardLimit - 1;

	    List<MyCommunityDto> list = Collections.emptyList();
	    if (totalCount > 0) {
	        if ("reply".equals(safeTab)) {
	            list = mapper.selectMyReplyList(memberNo, startRow, endRow);
	        } else if ("like".equals(safeTab)) {
	            list = mapper.selectMyLikeList(memberNo, startRow, endRow);
	        } else {
	            list = mapper.selectMyBoardList(memberNo, startRow, endRow);
	        }
	    }

	    Map<String, Object> pageInfo = new HashMap<>();
	    pageInfo.put("currentPage", currentPage);
	    pageInfo.put("maxPage", maxPage);
	    pageInfo.put("startPage", startPage);
	    pageInfo.put("endPage", endPage);
	    pageInfo.put("totalCount", totalCount);

	    Map<String, Object> result = new HashMap<>();
	    result.put("tab", safeTab);
	    result.put("list", list != null ? list : Collections.emptyList());
	    result.put("pageInfo", pageInfo);
	    result.put("boardCount", boardCount);
	    result.put("replyCount", replyCount);
	    result.put("likeCount", likeCount);
	    return result;
	}
	
	public Map<String, Object> selectEnergyComparison(int memberNo) {
	    LocalDate now = LocalDate.now();
	    int currYear = now.getYear();
	    int prevYear = currYear - 1;
	    int currMonth = now.getMonthValue();

	    String prevYearStr = String.valueOf(prevYear);
	    String currYearStr = String.valueOf(currYear);

	    List<EnergyUsageDto> rows = mapper.selectEnergyUsageForComparison(memberNo, prevYearStr, currYearStr);

	    // key: "energyTypeNo_YYYY-MM" -> usageAmount
	    Map<String, Double> usageMap = new HashMap<>();
	    if (rows != null) {
	        for (EnergyUsageDto row : rows) {
	            if (row.getUsageYm() != null && row.getUsageAmount() != null) {
	                usageMap.put(row.getEnergyTypeNo() + "_" + row.getUsageYm(), row.getUsageAmount());
	            }
	        }
	    }

	    int[] energyTypes = {1, 2, 3};
	    String[] energyNames = {"전기", "수도", "가스"};
	    String[] units = {"kWh", "m³", "m³"};

	    String prevCurrYm = String.format("%04d-%02d", prevYear, currMonth);
	    String thisCurrYm = String.format("%04d-%02d", currYear, currMonth);

	    // 1. 이번 달 비교 (전년 동월 = 100% 기준 정규화)
	    ArrayList<Map<String, Object>> currentMonthList = new ArrayList<>();
	    for (int i = 0; i < energyTypes.length; i++) {
	        int etNo = energyTypes[i];
	        Double prevUsage = usageMap.get(etNo + "_" + prevCurrYm);
	        Double currUsage = usageMap.get(etNo + "_" + thisCurrYm);

	        Double prevRate = null;
	        Double currRate = null;
	        Double diffAmount = null;
	        Double diffPercent = null;

	        if (prevUsage != null && prevUsage > 0) {
	            prevRate = 100.0;
	            if (currUsage != null) {
	                currRate = Math.round((currUsage / prevUsage) * 1000.0) / 10.0;
	                diffAmount = Math.round((currUsage - prevUsage) * 10.0) / 10.0;
	                diffPercent = Math.round(((currUsage - prevUsage) / prevUsage) * 1000.0) / 10.0;
	            }
	        } else if (currUsage != null) {
	            // 전년 기준 데이터가 없고 금년만 있는 경우
	            currRate = 100.0;
	        }

	        Map<String, Object> item = new LinkedHashMap<>();
	        item.put("energyTypeNo", etNo);
	        item.put("energyName", energyNames[i]);
	        item.put("unit", units[i]);
	        item.put("prevUsage", prevUsage);
	        item.put("currUsage", currUsage);
	        item.put("prevRate", prevRate);
	        item.put("currRate", currRate);
	        item.put("diffAmount", diffAmount);
	        item.put("diffPercent", diffPercent);
	        currentMonthList.add(item);
	    }

	    // 2. 연간 에너지별 1~12월 비교 (전기/수도/가스)
	    List<String> monthLabels = new ArrayList<>();
	    for (int m = 1; m <= 12; m++) {
	        monthLabels.add(m + "월");
	    }

	    Map<String, Object> yearlyMap = new LinkedHashMap<>();
	    for (int i = 0; i < energyTypes.length; i++) {
	        int etNo = energyTypes[i];
	        Double[] prevUsages = new Double[12];
	        Double[] currUsages = new Double[12];

	        for (int m = 1; m <= 12; m++) {
	            String pYm = String.format("%04d-%02d", prevYear, m);
	            String cYm = String.format("%04d-%02d", currYear, m);

	            prevUsages[m - 1] = usageMap.get(etNo + "_" + pYm);
	            // 미래 월은 강제로 null 처리 (전년 막대만 표시)
	            currUsages[m - 1] = (m <= currMonth) ? usageMap.get(etNo + "_" + cYm) : null;
	        }

	        Map<String, Object> etData = new LinkedHashMap<>();
	        etData.put("energyTypeNo", etNo);
	        etData.put("energyName", energyNames[i]);
	        etData.put("unit", units[i]);
	        etData.put("labels", monthLabels);
	        etData.put("prevUsages", Arrays.asList(prevUsages));
	        etData.put("currUsages", Arrays.asList(currUsages));
	        yearlyMap.put(String.valueOf(etNo), etData);
	    }

	    Map<String, Object> result = new HashMap<>();
	    result.put("currYear", currYear);
	    result.put("prevYear", prevYear);
	    result.put("currMonth", currMonth);
	    result.put("currentMonth", currentMonthList);
	    result.put("yearly", yearlyMap);
	    return result;
	}
}
