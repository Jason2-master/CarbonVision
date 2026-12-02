package kh.carbonvision.infoboard.controller;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/info-board")
public class InfoBoardController {

    // TODO: DB 연동 시 InfoBoardService / InfoBoardMapper 주입으로 교체
    private Map<Integer, Map<String, Object>> getDummyPosts() {
        Map<Integer, Map<String, Object>> posts = new HashMap<>();
        posts.put(108, Map.of(
            "resourceNo", 108,
            "title", "탄소중립포인트 에너지 분야 참여 방법 및 절감률 기준 안내",
            "content", "전기·상수도·도시가스 사용량을 과거 2년 평균 대비 절감한 비율에 따라 포인트를 지급하는 제도 안내 자료입니다.",
            "regDate", "2026-11-28",
            "viewCount", 343,
            "fileName", "탄소중립포인트_에너지_안내서.pdf"
        ));
        posts.put(107, Map.of(
            "resourceNo", 107,
            "title", "겨울철 난방비 절감을 위한 실내 적정온도 및 도시가스 절약 매뉴얼",
            "content", "실내 적정온도 유지, 보일러 외출모드 활용, 단열 시트 부착 등 가정에서 적용할 수 있는 에너지 절약 수칙입니다.",
            "regDate", "2026-11-24",
            "viewCount", 290,
            "fileName", "겨울철_에너지_절약_가이드.pdf"
        ));
        posts.put(106, Map.of(
            "resourceNo", 106,
            "title", "국가 2050 탄소중립 추진 방향 및 건물·생활 부문 감축 목표 요약",
            "content", "대구광역시 탄소중립지원센터 및 국가 자료를 바탕으로 정리한 탄소중립 주요 방향과 생활 부문 실천 과제입니다.",
            "regDate", "2026-11-19",
            "viewCount", 197,
            "fileName", ""
        ));
        posts.put(105, Map.of(
            "resourceNo", 105,
            "title", "지자체 에코마일리지 및 에너지 절약 인센티브 비교 정리",
            "content", "지자체별 에너지 절약 마일리지 적립 기준과 혜택을 비교할 수 있도록 정리한 자료입니다.",
            "regDate", "2026-11-15",
            "viewCount", 416,
            "fileName", "지자체_에코마일리지_비교표.xlsx"
        ));
        posts.put(104, Map.of(
            "resourceNo", 104,
            "title", "대기전력 차단 및 고효율 가전 활용을 통한 월간 전기요금 줄이기",
            "content", "멀티탭 스위치 관리, 냉장고 적정 적재율 유지, 세탁기 표준 코스 사용 등 전기 사용량을 줄이는 방법입니다.",
            "regDate", "2026-11-10",
            "viewCount", 159,
            "fileName", ""
        ));
        posts.put(103, Map.of(
            "resourceNo", 103,
            "title", "온실가스 배출계수 이해하기: 전기·수도·도시가스 감축량 산정 기준",
            "content", "사용량 통계 그래프에서 에너지 절감량을 탄소 감축량으로 환산할 때 적용되는 산정 기준을 설명합니다.",
            "regDate", "2026-11-04",
            "viewCount", 222,
            "fileName", "에너지원별_탄소감축_산정기준.pdf"
        ));
        return posts;
    }

    @GetMapping("/list")
    public String infoBoardList() {
        return "views/infoboard/InfoBoard";
    }

    @GetMapping("/detail")
    public String infoBoardDetail(@RequestParam("resourceNo") int resourceNo, Model model) {
        // TODO: DB 연동 시 infoBoardService.increaseViewCount(resourceNo) 및 infoBoardService.selectBoardDetail(resourceNo) 호출
        Map<String, Object> post = getDummyPosts().getOrDefault(resourceNo, Map.of(
            "resourceNo", resourceNo,
            "title", "게시글 상세 정보",
            "content", "해당 게시글의 본문 내용입니다.",
            "regDate", "2026-12-02",
            "viewCount", 1,
            "fileName", ""
        ));

        model.addAttribute("post", post);
        return "views/infoboard/InfoBoardDetail";
    }

    @GetMapping("/download")
    public ResponseEntity<Resource> downloadFile(@RequestParam("resourceNo") int resourceNo) {
        // TODO: DB 연동 시 실제 저장 경로(예: C:/carbonvision/upload/...)에서 파일을 읽어 반환하도록 교체
        Map<String, Object> post = getDummyPosts().get(resourceNo);
        String fileName = (post != null && post.get("fileName") != null && !post.get("fileName").toString().isEmpty())
                ? post.get("fileName").toString()
                : "첨부파일_" + resourceNo + ".txt";

        byte[] contentBytes = ("CarbonVision 정보게시판 첨부파일 (" + fileName + ")\n").getBytes(StandardCharsets.UTF_8);
        ByteArrayResource resource = new ByteArrayResource(contentBytes);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(
            ContentDisposition.attachment().filename(fileName, StandardCharsets.UTF_8).build()
        );
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

        return ResponseEntity.ok()
                .headers(headers)
                .contentLength(contentBytes.length)
                .body(resource);
    }
}