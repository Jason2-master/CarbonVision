package kh.carbonvision.board.controller;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.nio.file.Files;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpSession;
import kh.carbonvision.board.service.BoardService;
import kh.carbonvision.board.vo.Attachment;
import kh.carbonvision.board.vo.Board;
import kh.carbonvision.member.model.vo.Member;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/board")
@RequiredArgsConstructor
public class BoardController {

	private final BoardService bService;
	private final String uploadDir = System.getProperty("user.home") + File.separator + "carbonvision-upload" + File.separator + "board";

	@GetMapping("list")
	public String boardList(
			@RequestParam(value = "categoryNo", defaultValue = "0") int categoryNo,
			@RequestParam(value = "condition", required = false) String condition,
			@RequestParam(value = "keyword", required = false) String keyword,
			Model model) {

		Map<String, Object> params = new HashMap<>();
		params.put("categoryNo", categoryNo);
		params.put("condition", condition);
		params.put("keyword", keyword);

		List<Board> list = bService.selectBoardList(params);

		model.addAttribute("list", list);
		model.addAttribute("categoryNo", categoryNo);
		model.addAttribute("condition", condition);
		model.addAttribute("keyword", keyword);

		return "list";
	}

	@GetMapping("detail")
	public String boardDetail(@RequestParam("boardNo") long boardNo, Model model) {
		Board board = bService.selectBoardDetail(boardNo);
		if (board == null) {
			return "redirect:/board/list";
		}
		List<Attachment> attList = bService.selectAttachmentList(boardNo);

		model.addAttribute("board", board);
		model.addAttribute("attList", attList);
		return "detail";
	}

	@GetMapping("write")
	public String writeForm(HttpSession session) {
		if (session.getAttribute("loginUser") == null) {
			return "redirect:/member/logIn";
		}
		return "write";
	}

	@PostMapping("write")
	public String writeBoard(
			@ModelAttribute Board board,
			@RequestParam(value = "files", required = false) List<MultipartFile> files,
			HttpSession session) throws IOException {

		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null) {
			return "redirect:/member/logIn";
		}

		board.setMemberNo(loginUser.getMemberNo());
		if (board.getIsNotice() == null) {
			board.setIsNotice("N");
		}
		if (board.getAllowComment() == null) {
			board.setAllowComment("Y");
		}

		List<Attachment> attList = new ArrayList<>();
		if (files != null) {
			File dir = new File(uploadDir);
			if (!dir.exists()) {
				dir.mkdirs();
			}

			for (MultipartFile file : files) {
				if (file != null && !file.isEmpty()) {
					String originalName = file.getOriginalFilename();
					String ext = "";
					if (originalName != null && originalName.contains(".")) {
						ext = originalName.substring(originalName.lastIndexOf("."));
					}
					String changeName = UUID.randomUUID().toString() + ext;

					file.transferTo(new File(dir, changeName));

					Attachment att = new Attachment();
					att.setOriginalName(originalName);
					att.setChangeName(changeName);
					att.setFilePath(uploadDir);
					attList.add(att);
				}
			}
		}

		bService.insertBoard(board, attList);
		return "redirect:/board/detail?boardNo=" + board.getBoardNo();
	}

	@GetMapping("download")
	public ResponseEntity<Resource> downloadFile(@RequestParam("fileNo") long fileNo) {
		Attachment att = bService.selectAttachment(fileNo);
		if (att == null) {
			return ResponseEntity.notFound().build();
		}

		Path path = Paths.get(att.getFilePath(), att.getChangeName());
		Resource resource = new FileSystemResource(path);
		if (!resource.exists()) {
			return ResponseEntity.notFound().build();
		}

		String encodedName = URLEncoder.encode(att.getOriginalName(), StandardCharsets.UTF_8).replace("+", "%20");
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedName)
				.body(resource);
	}
	
	@GetMapping("image")
	public ResponseEntity<Resource> viewImage(@RequestParam("fileNo") long fileNo) throws IOException {
		Attachment att = bService.selectAttachment(fileNo);
		if (att == null) {
			return ResponseEntity.notFound().build();
		}
		Path path = Paths.get(att.getFilePath(), att.getChangeName());
		Resource resource = new FileSystemResource(path);
		if (!resource.exists()) {
			return ResponseEntity.notFound().build();
		}
		String contentType = Files.probeContentType(path);
		if (contentType == null) {
			contentType = "application/octet-stream";
		}
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_TYPE, contentType)
				.body(resource);
	}
}