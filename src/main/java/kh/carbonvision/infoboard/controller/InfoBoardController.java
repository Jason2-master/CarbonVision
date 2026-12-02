package kh.carbonvision.infoboard.controller;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import kh.carbonvision.infoboard.model.service.InfoBoardService;
import kh.carbonvision.infoboard.model.vo.Attachment;
import kh.carbonvision.infoboard.model.vo.InfoBoard;
import kh.carbonvision.member.model.vo.Member;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/info-board")
@RequiredArgsConstructor
public class InfoBoardController {

    private final InfoBoardService infoBoardService;

    private boolean isAdminUser(HttpSession session) {
        if (session == null) {
            return false;
        }
        Object obj = session.getAttribute("loginUser");
        if (!(obj instanceof Member loginUser)) {
            return false;
        }
        return "ADMIN".equals(loginUser.getMemberRole());
    }

    private Member getLoginAdmin(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object obj = session.getAttribute("loginUser");
        if (obj instanceof Member loginUser && "ADMIN".equals(loginUser.getMemberRole())) {
            return loginUser;
        }
        return null;
    }

    private void populateFileMeta(InfoBoard post) {
        if (post == null) {
            return;
        }
        Attachment att = infoBoardService.selectAttachment(post.getResourceNo());
        if (att != null && att.getOriginalName() != null && !att.getOriginalName().isBlank()) {
            post.setFileName(att.getOriginalName());
            post.setHasFile(true);
        } else {
            post.setFileName(null);
            post.setHasFile(false);
        }
    }

    @GetMapping("/list")
    public String infoBoardList(HttpSession session, Model model) {
        List<InfoBoard> boardList = infoBoardService.selectInfoBoardList();
        if (boardList != null) {
            for (InfoBoard item : boardList) {
                populateFileMeta(item);
            }
        }
        model.addAttribute("boardList", boardList);
        model.addAttribute("isAdmin", isAdminUser(session));
        return "views/infoboard/InfoBoard";
    }

    @GetMapping("/write")
    public String infoBoardWritePage(HttpSession session, Model model) {
        if (!isAdminUser(session)) {
            return "redirect:/info-board/list";
        }
        model.addAttribute("isAdmin", true);
        return "views/infoboard/InfoBoardWrite";
    }

    @PostMapping("/write")
    public String insertInfoBoard(
            @RequestParam("category") String category,
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam(value = "uploadFile", required = false) MultipartFile uploadFile,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Member admin = getLoginAdmin(session);
        if (admin == null) {
            return "redirect:/info-board/list";
        }

        if (!"POLICY".equals(category) && !"GUIDE".equals(category)) {
            redirectAttributes.addFlashAttribute("msg", "분류를 선택해주세요.");
            return "redirect:/info-board/write";
        }

        InfoBoard board = new InfoBoard();
        board.setCategory(category);
        board.setTitle(title);
        board.setContent(content);
        board.setMemberNo(admin.getMemberNo());

        try {
            int result = infoBoardService.insertInfoBoardWithFile(board, uploadFile);
            if (result > 0) {
                redirectAttributes.addFlashAttribute("msg", "자료가 등록되었습니다.");
            } else {
                redirectAttributes.addFlashAttribute("msg", "자료 등록에 실패했습니다.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("msg", "첨부파일 저장 중 오류가 발생했습니다.");
        }
        return "redirect:/info-board/list";
    }

    @GetMapping("/detail")
    public String infoBoardDetail(@RequestParam("resourceNo") int resourceNo, HttpSession session, Model model) {
        InfoBoard post = infoBoardService.selectInfoBoardDetail(resourceNo);
        if (post == null) {
            return "redirect:/info-board/list";
        }
        populateFileMeta(post);
        model.addAttribute("post", post);
        model.addAttribute("isAdmin", isAdminUser(session));
        return "views/infoboard/InfoBoardDetail";
    }

    @PostMapping("/delete")
    public String deleteInfoBoard(
            @RequestParam("resourceNo") int resourceNo,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAdminUser(session)) {
            return "redirect:/info-board/list";
        }

        int result = infoBoardService.deleteInfoBoardWithFile(resourceNo);
        if (result > 0) {
            redirectAttributes.addFlashAttribute("msg", "게시물이 삭제되었습니다.");
        } else {
            redirectAttributes.addFlashAttribute("msg", "게시물 삭제에 실패했습니다.");
        }
        return "redirect:/info-board/list";
    }

    @GetMapping("/download")
    public ResponseEntity<Resource> downloadFile(@RequestParam("resourceNo") int resourceNo) {
        Attachment att = infoBoardService.selectAttachment(resourceNo);
        if (att == null || att.getFilePath() == null) {
            return ResponseEntity.notFound().build();
        }

        Path filePath = Paths.get(att.getFilePath());
        if (!Files.exists(filePath)) {
            return ResponseEntity.notFound().build();
        }

        String downloadName = (att.getOriginalName() != null && !att.getOriginalName().isBlank())
                ? att.getOriginalName()
                : "첨부파일_" + resourceNo;

        FileSystemResource resource = new FileSystemResource(filePath.toFile());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(
                ContentDisposition.attachment().filename(downloadName, StandardCharsets.UTF_8).build()
        );
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

        return ResponseEntity.ok()
                .headers(headers)
                .contentLength(filePath.toFile().length())
                .body(resource);
    }

    @GetMapping("/edit")
    public String infoBoardEditPage(@RequestParam("resourceNo") int resourceNo, HttpSession session, Model model) {
        if (!isAdminUser(session)) {
            return "redirect:/info-board/list";
        }
        InfoBoard post = infoBoardService.selectInfoBoardForEdit(resourceNo);
        if (post == null) {
            return "redirect:/info-board/list";
        }
        populateFileMeta(post);
        model.addAttribute("post", post);
        model.addAttribute("isAdmin", true);
        return "views/infoboard/InfoBoardEdit";
    }

    @PostMapping("/edit")
    public String updateInfoBoard(
            @RequestParam("resourceNo") int resourceNo,
            @RequestParam("category") String category,
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam(value = "uploadFile", required = false) MultipartFile uploadFile,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAdminUser(session)) {
            return "redirect:/info-board/list";
        }

        if (!"POLICY".equals(category) && !"GUIDE".equals(category)) {
            redirectAttributes.addFlashAttribute("msg", "분류를 선택해주세요.");
            return "redirect:/info-board/edit?resourceNo=" + resourceNo;
        }

        InfoBoard board = new InfoBoard();
        board.setResourceNo(resourceNo);
        board.setCategory(category);
        board.setTitle(title);
        board.setContent(content);

        try {
            int result = infoBoardService.updateInfoBoardWithFile(board, uploadFile);
            if (result > 0) {
                redirectAttributes.addFlashAttribute("msg", "자료가 수정되었습니다.");
            } else {
                redirectAttributes.addFlashAttribute("msg", "자료 수정에 실패했습니다.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("msg", "첨부파일 수정 중 오류가 발생했습니다.");
        }
        return "redirect:/info-board/detail?resourceNo=" + resourceNo;
    }

    @PostMapping("/delete-file")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deleteInfoBoardFile(
            @RequestParam("resourceNo") int resourceNo,
            HttpSession session) {
        Map<String, Object> body = new HashMap<>();
        if (!isAdminUser(session)) {
            body.put("success", false);
            body.put("message", "권한이 없습니다.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }
        infoBoardService.deleteInfoBoardAttachment(resourceNo);
        body.put("success", true);
        return ResponseEntity.ok(body);
    }
}