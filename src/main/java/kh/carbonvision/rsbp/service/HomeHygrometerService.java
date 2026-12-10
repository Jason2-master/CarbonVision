package kh.carbonvision.rsbp.service;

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