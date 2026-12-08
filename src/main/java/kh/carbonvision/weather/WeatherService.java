package kh.carbonvision.weather;

import java.util.List;
import java.util.Map;
import java.time.Duration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class WeatherService {
	@Value("${WEATHER_KAKAO_REST_API_KEY:}")
	private String kakaoApiKey;
	private final RestClient restClient = createRestClient();

	private RestClient createRestClient() {
		SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
		factory.setConnectTimeout(Duration.ofSeconds(3));
		factory.setReadTimeout(Duration.ofSeconds(5));
		return RestClient.builder().requestFactory(factory).build();
	}

	public String getRegionName(double latitude, double longitude) {
		if (kakaoApiKey == null || kakaoApiKey.isBlank()) {
			return "지역 확인 불가";
		}
		Map<?, ?> response = restClient.get()
				.uri("https://dapi.kakao.com/v2/local/geo/coord2regioncode.json?x={x}&y={y}", longitude, latitude)
				.header("Authorization", "KakaoAK " + kakaoApiKey).retrieve().body(Map.class);
		if (response != null && response.get("documents") instanceof List<?> documents) {
			for (Object item : documents) {
				if (item instanceof Map<?, ?> region && "H".equals(region.get("region_type"))) {
					return String.valueOf(region.get("region_1depth_name")) + " "
							+ String.valueOf(region.get("region_2depth_name"));
				}
			}
		}
		return "지역 확인 불가";
	}

	public Map<?, ?> getWeather(double latitude, double longitude) {
		return restClient.get().uri("https://api.open-meteo.com/v1/forecast"
				+ "?latitude={latitude}&longitude={longitude}"
				+ "&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m,is_day"
				+ "&daily=temperature_2m_max,temperature_2m_min" + "&timezone=Asia/Seoul" + "&wind_speed_unit=ms"
				+ "&forecast_days=1", latitude, longitude).retrieve().body(Map.class);
	}
}
