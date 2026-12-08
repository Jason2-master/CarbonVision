package kh.carbonvision.admin.model.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import kh.carbonvision.admin.model.dto.PendingBillDto;
import kh.carbonvision.admin.model.dto.PendingReportDto;
import kh.carbonvision.admin.model.mapper.AdminMapper;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminService {

    private static final Path LOGIN_LOG_DIR = Paths.get("C:/logs/member");

    private final AdminMapper adminMapper;

    /**
     * 관리자 마이페이지 대시보드 전체 데이터 조회
     */
    public Map<String, Object> selectAdminDashboard(String period) {
        int pendingBillCount = adminMapper.selectPendingBillCount();
        List<PendingBillDto> pendingBillList = adminMapper.selectPendingBillList();

        int pendingReportCount = adminMapper.selectPendingReportCount();
        List<PendingReportDto> pendingReportList = adminMapper.selectPendingReportList();

        ArrayList<Map<String, Object>> loginStats = getLoginStats(period);

        Map<String, Object> result = new HashMap<>();
        result.put("pendingBillCount", pendingBillCount);
        result.put("pendingBillList", pendingBillList != null ? pendingBillList : Collections.emptyList());
        result.put("pendingReportCount", pendingReportCount);
        result.put("pendingReportList", pendingReportList != null ? pendingReportList : Collections.emptyList());
        result.put("loginStats", loginStats);
        return result;
    }

    /**
     * C:/logs/member/login.log* 파일 파싱하여 기간별 로그인 현황 집계 (ADMIN 계정 제외)
     */
    public ArrayList<Map<String, Object>> getLoginStats(String period) {
        String safePeriod = (period != null) ? period.trim() : "1w";
        LocalDate today = LocalDate.now();
        YearMonth currentYm = YearMonth.now();

        boolean isMonthly = "3m".equals(safePeriod) || "6m".equals(safePeriod);
        LocalDate startDate;
        Map<String, Long> countMap = new LinkedHashMap<>();

        if ("1m".equals(safePeriod)) {
            startDate = today.minusDays(29);
            for (int i = 29; i >= 0; i--) {
                countMap.put(today.minusDays(i).toString(), 0L);
            }
        } else if ("3m".equals(safePeriod)) {
            startDate = currentYm.minusMonths(2).atDay(1);
            for (int i = 2; i >= 0; i--) {
                countMap.put(currentYm.minusMonths(i).toString(), 0L);
            }
        } else if ("6m".equals(safePeriod)) {
            startDate = currentYm.minusMonths(5).atDay(1);
            for (int i = 5; i >= 0; i--) {
                countMap.put(currentYm.minusMonths(i).toString(), 0L);
            }
        } else {
            // 기본값: 최근 1주 (1w)
            startDate = today.minusDays(6);
            for (int i = 6; i >= 0; i--) {
                countMap.put(today.minusDays(i).toString(), 0L);
            }
        }

        if (Files.exists(LOGIN_LOG_DIR) && Files.isDirectory(LOGIN_LOG_DIR)) {
            try (Stream<Path> files = Files.list(LOGIN_LOG_DIR)) {
                files.filter(Files::isRegularFile)
                     .filter(p -> {
                         String fileName = p.getFileName().toString();
                         return "login.log".equals(fileName) || fileName.startsWith("login.log.");
                     })
                     .forEach(file -> parseLoginLogFile(file, startDate, today, isMonthly, countMap));
            } catch (IOException e) {
                // 로그 폴더 읽기 실패 시에도 0건 데이터로 화면 유지
            }
        }

        ArrayList<Map<String, Object>> stats = new ArrayList<>();
        for (Map.Entry<String, Long> entry : countMap.entrySet()) {
            String key = entry.getKey();
            String label = isMonthly
                    ? key.substring(2).replace("-", ".")   // YYYY-MM -> YY.MM
                    : key.substring(5).replace("-", ".");  // YYYY-MM-DD -> MM.DD

            Map<String, Object> item = new HashMap<>();
            item.put("label", label);
            item.put("count", entry.getValue());
            stats.add(item);
        }
        return stats;
    }

    private void parseLoginLogFile(Path file, LocalDate startDate, LocalDate today,
                                   boolean isMonthly, Map<String, Long> countMap) {
        try (BufferedReader br = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.length() < 10 || !line.contains("LOGIN_SUCCESS|")) {
                    continue;
                }
                // 관리자 계정 로그인은 그래프 집계에서 제외
                if (!line.contains("|role=USER|")) {
                    continue;
                }

                try {
                    LocalDate logDate = LocalDate.parse(line.substring(0, 10));
                    if (logDate.isBefore(startDate) || logDate.isAfter(today)) {
                        continue;
                    }

                    String key = isMonthly
                            ? YearMonth.from(logDate).toString()
                            : logDate.toString();

                    if (countMap.containsKey(key)) {
                        countMap.put(key, countMap.get(key) + 1);
                    }
                } catch (DateTimeParseException ignored) {
                    // 날짜 형식이 맞지 않는 줄은 무시
                }
            }
        } catch (IOException ignored) {
            // 개별 로그 파일 읽기 실패 시 건너뜀
        }
    }
}