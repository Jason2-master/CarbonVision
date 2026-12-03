package kh.carbonvision.billanalysis.service;

import java.util.Base64;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import kh.carbonvision.billanalysis.dto.BillAnalysisDto;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class GeminiBillService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.model}")
    private String model;

    @Value("${gemini.api.base-url}")
    private String baseUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestTemplate restTemplate = new RestTemplate();

    public BillAnalysisDto analyzeBillImage(MultipartFile file) throws Exception {
        String base64Image = Base64.getEncoder().encodeToString(file.getBytes());
        String mimeType = (file.getContentType() != null) ? file.getContentType() : "image/png";
        String url = String.format("%s/%s:generateContent?key=%s", baseUrl, model, apiKey);

        String prompt = """
                너는 한국 공공요금 고지서(전기, 수도, 도시가스) 분석기다.
                이미지를 보고 아래 4개 항목만 정확히 추출해 순수 JSON으로만 답하라.

                [추출 규칙]
                1. energyType: 고지서 제목이나 에너지 종류를 보고 "전기", "수도", "도시가스" 중 하나만 반환한다.
                2. billingMonth: 실제 에너지 '사용기간'(예: 2026.09.01~2026.09.30) 또는 '검침일'의 연-월을 "YYYY-MM" 형식으로 반환한다. '납부기한'이나 '청구월'이 다른 달이어도 반드시 실제 사용기간의 월(예: "2026-09")을 우선한다.
                3. usageAmount: '사용량 및 검침정보'의 '사용량' 항목 또는 '요금 상세내역'에 적힌 이번 기간 사용량 숫자만 반환한다. '최근 6개월 사용량 추이' 막대그래프의 다른 달 숫자, 전월지침, 당월지침, 요금(원) 숫자는 절대 넣지 않는다.
                4. unit: 사용량 단위("kWh", "㎥", "MJ")를 반환한다.

                [출력 형식 예시]
                {"energyType":"전기","billingMonth":"2026-09","usageAmount":325,"unit":"kWh"}

                설명 문장이나 ```json 같은 마크다운 기호 없이 JSON 객체만 출력하라.
                """;

        Map<String, Object> body = Map.of(
                "generationConfig", Map.of(
                        "temperature", 0.0,
                        "responseMimeType", "application/json"
                ),
                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of("text", prompt),
                                        Map.of(
                                                "inline_data", Map.of(
                                                        "mime_type", mimeType,
                                                        "data", base64Image
                                                )
                                        )
                                )
                        )
                )
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<String> response = restTemplate.postForEntity(
                url,
                new HttpEntity<>(body, headers),
                String.class
        );

        JsonNode root = objectMapper.readTree(response.getBody());
        String rawText = root.path("candidates").get(0)
                .path("content").path("parts").get(0)
                .path("text").asText().trim();

        String cleanJson = rawText
                .replaceAll("^```json\\s*", "")
                .replaceAll("^```\\s*", "")
                .replaceAll("\\s*```$", "")
                .trim();

        return objectMapper.readValue(cleanJson, BillAnalysisDto.class);
    }
}