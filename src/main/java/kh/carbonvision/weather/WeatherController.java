package kh.carbonvision.weather;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/weather")
@RequiredArgsConstructor
public class WeatherController {
    private final WeatherService weatherService;
    @GetMapping("/region")
    public Map<String, String> getRegion(
            @RequestParam("latitude") double latitude,
            @RequestParam("longitude") double longitude) {
        if (!isValidCoordinate(latitude, longitude)) {
            return Map.of("region", "지역 확인 불가");
        }
        try {
            String region = weatherService.getRegionName(latitude, longitude);
            return Map.of("region", region);
        } catch (Exception e) {
            System.out.println("지역 조회 오류: " + e.getClass().getSimpleName());
            return Map.of("region", "지역 확인 불가");
        }
    }
    @GetMapping("/current")
    public ResponseEntity<?> getWeather(
            @RequestParam("latitude") double latitude,
            @RequestParam("longitude") double longitude) {
        if (!isValidCoordinate(latitude, longitude)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "잘못된 좌표입니다."));
        }
        try {
            Map<?, ?> weather = weatherService.getWeather(latitude, longitude);
            if (weather == null || !weather.containsKey("current")
                    || !weather.containsKey("daily")) {
                return ResponseEntity.status(502)
                        .body(Map.of("error", "날씨 데이터가 없습니다."));
            }
            return ResponseEntity.ok(weather);
        } catch (Exception e) {
            System.out.println("날씨 조회 오류: " + e.getClass().getSimpleName());
            return ResponseEntity.status(502)
                    .body(Map.of("error", "날씨 정보를 가져올 수 없습니다."));
        }
    }
    private boolean isValidCoordinate(double latitude, double longitude) {
        return Double.isFinite(latitude)
                && Double.isFinite(longitude)
                && latitude >= -90 && latitude <= 90
                && longitude >= -180 && longitude <= 180;
    }
}
