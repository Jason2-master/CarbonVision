package kh.carbonvision.rsbp.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kh.carbonvision.rsbp.dto.HomeHygrometerDto;
import kh.carbonvision.rsbp.mapper.HomeHygrometerMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class HomeHygrometerService {

    private final HomeHygrometerMapper homeHygrometerMapper;

    @Transactional
    public void saveMeasurement(HomeHygrometerDto dto) {
        homeHygrometerMapper.insertMeasurement(dto);
    }

    // 회원별 최신 온습도 데이터 조회
    @Transactional(readOnly = true)
    public HomeHygrometerDto selectLatestMeasurement(Long memberNo) {
        return homeHygrometerMapper.selectLatestMeasurement(memberNo);
    }
    
    // 온습도 그래프 추이 데이터 조회 (type: daily / weekly)
    @Transactional(readOnly = true)
    public Map<String, Object> getTrendData(Long memberNo, String type) {
        boolean isWeekly = "weekly".equalsIgnoreCase(type);
        List<String> labels = new ArrayList<>();
        Double[] temps;
        Double[] humidities;

        if (isWeekly) {
        	LocalDate startDate = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
            DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("MM.dd(E)", Locale.KOREAN);
            String[] parts = {"00~06", "07~12", "13~18", "19~23"};

            for (int d = 0; d < 7; d++) {
                String dayLabel = startDate.plusDays(d).format(dateFmt);
                for (String part : parts) {
                    labels.add(dayLabel + " " + part);
                }
            }

            temps = new Double[28];
            humidities = new Double[28];

            List<HomeHygrometerDto> rows = homeHygrometerMapper.selectWeeklyTrend(memberNo);
            for (HomeHygrometerDto row : rows) {
                if (row.getSlotIndex() != null && row.getSlotIndex() >= 0 && row.getSlotIndex() < 28) {
                    temps[row.getSlotIndex()] = row.getTemp();
                    humidities[row.getSlotIndex()] = row.getHumidity();
                }
            }
        } else {
            for (int h = 0; h < 24; h++) {
                labels.add(String.format("%02d시", h));
            }

            temps = new Double[24];
            humidities = new Double[24];

            List<HomeHygrometerDto> rows = homeHygrometerMapper.selectDailyTrend(memberNo);
            for (HomeHygrometerDto row : rows) {
                if (row.getSlotIndex() != null && row.getSlotIndex() >= 0 && row.getSlotIndex() < 24) {
                    temps[row.getSlotIndex()] = row.getTemp();
                    humidities[row.getSlotIndex()] = row.getHumidity();
                }
            }
        }

        HomeHygrometerDto latest = homeHygrometerMapper.selectLatestMeasurement(memberNo);

        Map<String, Object> result = new HashMap<>();
        result.put("type", isWeekly ? "weekly" : "daily");
        result.put("labels", labels);
        result.put("temps", Arrays.asList(temps));
        result.put("humidities", Arrays.asList(humidities));
        result.put("latest", latest);
        return result;
    }

//    // 1분 지난 데이터 삭제 테스트 (매분 0초 실행)
//    @Scheduled(cron = "0 * * * * *")
//    @Transactional
//    public void deleteExpiredMeasurements() {
//        int deletedCount = homeHygrometerMapper.deleteOldMeasurements();
//        log.info("[HOME_HYGROMETER] 1분 경과 데이터 {}건 삭제", deletedCount);
//    }

    // 매일 새벽 3시마다 7일 경과 데이터 삭제
    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void deleteExpiredMeasurements() {
        int deletedCount = homeHygrometerMapper.deleteOldMeasurements();
        log.info("[HOME_HYGROMETER] 7일 경과 데이터 {}건 삭제", deletedCount);
    }
}