package kh.carbonvision.board.controller;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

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
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import kh.carbonvision.board.service.BoardService;
import kh.carbonvision.board.vo.Attachment;
import kh.carbonvision.board.vo.Board;
import kh.carbonvision.board.vo.Reply;
import kh.carbonvision.board.vo.Report;
import kh.carbonvision.board.vo.Sanction;
import kh.carbonvision.member.model.vo.Member;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/board")
@RequiredArgsConstructor
public class BoardController {

	private final BoardService bService;
	private final String uploadDir = System.getProperty("user.home") + File.separator + "carbonvision-upload" + File.separator + "board";

	/** 업로드 허용 확장자 화이트리스트. 목록에 없는 확장자(.html, .js, .jsp, .exe, .sh, .bat 등)는 저장하지 않습니다. */
	private static final Set<String> ALLOWED_FILE_EXTENSIONS = Set.of(
			"jpg", "jpeg", "png", "gif", "webp", "bmp",
			"pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "csv", "md", "rtf", "odt", "ods", "odp",
			"hwp", "hwpx",
			"zip", "7z", "rar", "tar", "gz");

	/** 회원 관리 탭에서 고를 수 있는 직접 제재 종류입니다. */
	private static final List<String> MEMBER_SANCTION_TYPES = List.of(
			"경고", "3일 정지", "7일 정지", "30일 정지", "영구 차단");

	@GetMapping("list")
	public String boardList(
			@RequestParam(value = "categoryNo", defaultValue = "0") int categoryNo,
			@RequestParam(value = "condition", required = false) String condition,
			@RequestParam(value = "keyword", required = false) String keyword,
			@RequestParam(value = "writerNo", required = false) Integer writerNo,
			@RequestParam(value = "sort", defaultValue = "latest") String sort,
			@RequestParam(value = "page", defaultValue = "1") int page,
			HttpSession session,
			Model model) {

		int boardLimit = 10;
		int pageLimit = 5;

		int totalCount = bService.selectBoardCount(categoryNo, condition, keyword, writerNo);
		int maxPage = Math.max(1, (int) Math.ceil((double) totalCount / boardLimit));
		if (page < 1) page = 1;
		if (page > maxPage) page = maxPage;

		int startRow = (page - 1) * boardLimit + 1;
		int endRow = page * boardLimit;

		int startPage = ((page - 1) / pageLimit) * pageLimit + 1;
		int endPage = Math.min(startPage + pageLimit - 1, maxPage);

		List<Board> list = bService.selectBoardList(categoryNo, condition, keyword, sort, startRow, endRow, writerNo);
		List<Board> bestList = List.of();
		if (page == 1 && categoryNo == 0 && writerNo == null
				&& (keyword == null || keyword.isBlank()) && "latest".equals(sort)) {
			bestList = bService.selectBestBoardList();
		}

		model.addAttribute("list", list);
		model.addAttribute("totalCount", totalCount);
		model.addAttribute("bestList", bestList);
		model.addAttribute("categoryNo", categoryNo);
		model.addAttribute("condition", condition);
		model.addAttribute("keyword", keyword);
		model.addAttribute("writerNo", writerNo);
		model.addAttribute("sort", sort);
		model.addAttribute("currentPage", page);
		model.addAttribute("maxPage", maxPage);
		model.addAttribute("startPage", startPage);
		model.addAttribute("endPage", endPage);

		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser != null && session.getAttribute("sanctionAlertShown") == null && !model.containsAttribute("sanctionMsg")) {
			Sanction sanction = bService.selectActiveSanction(loginUser.getMemberNo());
			if (sanction != null) {
				String msg = "영구 차단".equals(sanction.getSanctionType())
						? "영구 차단된 계정입니다. (사유: " + sanction.getSanctionReason() + ")"
						: "활동 정지된 계정입니다. (해제일: " + sanction.getEndAt() + " / 사유: " + sanction.getSanctionReason() + ")";
				model.addAttribute("sanctionMsg", msg);
				session.setAttribute("sanctionAlertShown", true);
			}
		}
		String myTier = loginUser != null ? bService.selectMemberTier(loginUser.getMemberNo()) : null;
		model.addAttribute("myTier", myTier);
		boolean isAdmin = loginUser != null && "ADMIN".equalsIgnoreCase(loginUser.getMemberRole());
		model.addAttribute("isAdmin", isAdmin);

		return "list";
	}

	@GetMapping("detail")
	public String boardDetail(
			@RequestParam("boardNo") long boardNo,
			@RequestParam(value = "page", defaultValue = "1") int page,
			@RequestParam(value = "categoryNo", defaultValue = "0") int categoryNo,
			@RequestParam(value = "condition", required = false) String condition,
			@RequestParam(value = "keyword", required = false) String keyword,
			@RequestParam(value = "writerNo", required = false) Integer writerNo,
			@RequestParam(value = "sort", defaultValue = "latest") String sort,
			HttpSession session,
			Model model,
			RedirectAttributes ra) {
		Board board = bService.selectBoardOne(boardNo);
		if (board == null) {
			// 삭제되었거나 없는 글: 조용히 목록으로 튕기지 않고 안내 메시지를 남기며, 보던 필터·페이지도 유지합니다.
			ra.addFlashAttribute("errorMsg", "삭제되었거나 존재하지 않는 게시글입니다.");
			ra.addAttribute("page", page);
			ra.addAttribute("categoryNo", categoryNo);
			ra.addAttribute("sort", sort);
			if (condition != null) ra.addAttribute("condition", condition);
			if (keyword != null) ra.addAttribute("keyword", keyword);
			if (writerNo != null) ra.addAttribute("writerNo", writerNo);
			return "redirect:/board/list";
		}

		Member loginUser = (Member) session.getAttribute("loginUser");
		boolean isWriter = loginUser != null && loginUser.getMemberNo() == board.getMemberNo();
		boolean isAdmin = loginUser != null && "ADMIN".equalsIgnoreCase(loginUser.getMemberRole());

		@SuppressWarnings("unchecked")
		Set<Long> viewedBoards = (Set<Long>) session.getAttribute("viewedBoards");
		if (viewedBoards == null) {
			viewedBoards = new HashSet<>();
			session.setAttribute("viewedBoards", viewedBoards);
		}

		if (!viewedBoards.contains(boardNo)) {
			bService.increaseViewCount(boardNo);
			board.setViewCount(board.getViewCount() + 1);
			viewedBoards.add(boardNo);
		}

		List<Attachment> attList = bService.selectAttachmentList(boardNo);
		List<Reply> replyList = bService.selectReplyList(boardNo);
		boolean liked = loginUser != null && bService.isLiked(boardNo, loginUser.getMemberNo());
		boolean scrapped = loginUser != null && bService.isScrapped(boardNo, loginUser.getMemberNo());
		Integer loginMemberNo = (loginUser != null) ? loginUser.getMemberNo() : null;

		model.addAttribute("board", board);
		model.addAttribute("attList", attList);
		model.addAttribute("replyList", replyList);
		model.addAttribute("loginMemberNo", loginMemberNo);
		model.addAttribute("isAdmin", isAdmin);
		model.addAttribute("canEdit", isWriter);
		model.addAttribute("canDelete", isWriter || isAdmin);
		model.addAttribute("liked", liked);
		model.addAttribute("scrapped", scrapped);

		// 상세에서 '목록으로' 돌아갈 때 원래 보던 필터·정렬·페이지를 그대로 복원하기 위해 함께 전달합니다.
		model.addAttribute("page", page);
		model.addAttribute("categoryNo", categoryNo);
		model.addAttribute("condition", condition);
		model.addAttribute("keyword", keyword);
		model.addAttribute("writerNo", writerNo);
		model.addAttribute("sort", sort);
		return "detail";
	}

	/** 작성자 미니 프로필: 목록·상세에서 작성자 닉네임을 누르면 닉네임·티어·가입일·작성 글/댓글 수를 JSON으로 돌려줍니다. */
	@GetMapping("writer/profile")
	@ResponseBody
	public Map<String, Object> writerProfile(@RequestParam("memberNo") int memberNo) {
		Map<String, Object> res = new HashMap<>();
		Map<String, Object> profile = bService.selectWriterProfile(memberNo);
		if (profile == null || profile.isEmpty()) {
			res.put("ok", false);
			return res;
		}
		res.put("ok", true);
		res.putAll(profile);
		return res;
	}

	@PostMapping("like")
	@ResponseBody
	public Map<String, Object> toggleLike(@RequestParam("boardNo") long boardNo, HttpSession session) {
		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null) {
			Map<String, Object> res = new HashMap<>();
			res.put("needLogin", true);
			return res;
		}
		Sanction sanction = bService.selectActiveSanction(loginUser.getMemberNo());
		if (sanction != null) {
			Map<String, Object> res = new HashMap<>();
			res.put("success", false);
			res.put("message", sanctionMessage(sanction, "좋아요를 누를"));
			return res;
		}
		return bService.toggleLike(boardNo, loginUser.getMemberNo());
	}

	@PostMapping("scrap")
	@ResponseBody
	public Map<String, Object> toggleScrap(@RequestParam("boardNo") long boardNo, HttpSession session) {
		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null) {
			Map<String, Object> res = new HashMap<>();
			res.put("needLogin", true);
			return res;
		}
		Sanction sanction = bService.selectActiveSanction(loginUser.getMemberNo());
		if (sanction != null) {
			Map<String, Object> res = new HashMap<>();
			res.put("success", false);
			res.put("message", sanctionMessage(sanction, "스크랩할"));
			return res;
		}
		return bService.toggleScrap(boardNo, loginUser.getMemberNo());
	}

	@GetMapping("scrap")
	public String scrapList(HttpSession session, Model model) {
		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null) {
			return "redirect:/member/logIn";
		}
		List<Board> list = bService.selectScrapBoardList(loginUser.getMemberNo());
		model.addAttribute("list", list);
		return "scrap";
	}

	@PostMapping("report")
	@ResponseBody
	public Map<String, Object> insertReport(
			@RequestParam("targetType") String targetType,
			@RequestParam("targetNo") long targetNo,
			@RequestParam("reportReason") String reportReason,
			@RequestParam(value = "reportContent", required = false) String reportContent,
			HttpSession session) {

		Map<String, Object> res = new HashMap<>();
		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null) {
			res.put("needLogin", true);
			return res;
		}

		Sanction sanction = bService.selectActiveSanction(loginUser.getMemberNo());
		if (sanction != null) {
			res.put("success", false);
			res.put("message", sanctionMessage(sanction, "신고할"));
			return res;
		}

		if (!"BOARD".equals(targetType) && !"REPLY".equals(targetType)) {
			res.put("success", false);
			res.put("message", "잘못된 신고 대상입니다.");
			return res;
		}

		if (reportReason == null || reportReason.isBlank()) {
			res.put("success", false);
			res.put("message", "신고 사유를 선택해 주세요.");
			return res;
		}

		// 상세 내용은 500자까지 저장합니다. (DB 컬럼 길이를 넣는 ORA-12899 방지)
		String reportDetail = reportContent != null ? reportContent.trim() : "";
		if (reportDetail.length() > 500) {
			res.put("success", false);
			res.put("message", "신고 상세 내용은 500자까지 입력할 수 있습니다.");
			return res;
		}

		// 없는 대상이나 삭제·숨김된 대상은 신고 row를 만들지 않습니다.
		Report target = bService.selectReportTarget(targetType, targetNo);
		if (target == null || !"Y".equals(target.getTargetStatus())) {
			res.put("success", false);
			res.put("message", "삭제되었거나 존재하지 않는 대상입니다.");
			return res;
		}
		// 본인 글·댓글은 서버에서도 신고할 수 없습니다. (화면에서만 숨기면 API 직접 호출로 우회됩니다)
		if (target.getTargetMemberNo() == loginUser.getMemberNo()) {
			res.put("success", false);
			res.put("message", "본인이 작성한 글·댓글은 신고할 수 없습니다.");
			return res;
		}

		if (bService.isReported(loginUser.getMemberNo(), targetType, targetNo)) {
			res.put("success", false);
			res.put("message", "이미 신고한 항목입니다.");
			return res;
		}

		Report report = new Report();
		report.setMemberNo(loginUser.getMemberNo());
		report.setTargetType(targetType);
		report.setTargetNo(targetNo);
		report.setReportReason(reportReason.trim());
		report.setReportContent(reportDetail);

		int result = bService.insertReport(report);
		res.put("success", result > 0);
		return res;
	}

	@GetMapping("reply/list")
	@ResponseBody
	public List<Reply> selectReplyList(@RequestParam("boardNo") long boardNo) {
		return bService.selectReplyList(boardNo);
	}

	@PostMapping("reply/write")
	@ResponseBody
	public Map<String, Object> insertReply(
			@RequestParam("boardNo") long boardNo,
			@RequestParam("replyContent") String replyContent,
			HttpSession session) {

		Map<String, Object> res = new HashMap<>();
		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null) {
			res.put("needLogin", true);
			return res;
		}

		Sanction sanction = bService.selectActiveSanction(loginUser.getMemberNo());
		if (sanction != null) {
			res.put("success", false);
			res.put("message", sanctionMessage(sanction, "댓글을 작성할"));
			return res;
		}

		Board board = bService.selectBoardOne(boardNo);
		if (board == null || !"Y".equals(board.getAllowComment())) {
			res.put("success", false);
			res.put("message", "댓글이 허용되지 않은 게시글입니다.");
			return res;
		}

		if (replyContent == null || replyContent.isBlank()) {
			res.put("success", false);
			res.put("message", "댓글 내용을 입력하세요.");
			return res;
		}

		Reply reply = new Reply();
		reply.setBoardNo(boardNo);
		reply.setMemberNo(loginUser.getMemberNo());
		reply.setReplyContent(replyContent.trim());

		int result = bService.insertReply(reply);
		res.put("success", result > 0);
		if (result > 0) {
			res.put("replyList", bService.selectReplyList(boardNo));
		}
		return res;
	}

	@PostMapping("reply/update")
	@ResponseBody
	public Map<String, Object> updateReply(
			@RequestParam("replyNo") long replyNo,
			@RequestParam("boardNo") long boardNo,
			@RequestParam("replyContent") String replyContent,
			HttpSession session) {

		Map<String, Object> res = new HashMap<>();
		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null) {
			res.put("needLogin", true);
			return res;
		}

		// 글 수정과 같은 기준으로 정지·차단 회원은 댓글 수정도 막습니다.
		Sanction sanction = bService.selectActiveSanction(loginUser.getMemberNo());
		if (sanction != null) {
			res.put("success", false);
			res.put("message", sanctionMessage(sanction, "댓글을 수정할"));
			return res;
		}

		if (replyContent == null || replyContent.isBlank()) {
			res.put("success", false);
			res.put("message", "댓글 내용을 입력하세요.");
			return res;
		}

		int result = bService.updateReply(replyNo, loginUser.getMemberNo(), replyContent.trim());
		res.put("success", result > 0);
		if (result > 0) {
			res.put("replyList", bService.selectReplyList(boardNo));
		} else {
			res.put("message", "본인이 작성한 댓글만 수정할 수 있습니다.");
		}
		return res;
	}

	@PostMapping("reply/delete")
	@ResponseBody
	public Map<String, Object> deleteReply(
			@RequestParam("replyNo") long replyNo,
			@RequestParam("boardNo") long boardNo,
			HttpSession session) {

		Map<String, Object> res = new HashMap<>();
		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null) {
			res.put("needLogin", true);
			return res;
		}

		boolean isAdmin = "ADMIN".equalsIgnoreCase(loginUser.getMemberRole());
		int result = isAdmin
				? bService.deleteReplyByAdmin(replyNo)
				: bService.deleteReply(replyNo, loginUser.getMemberNo());
		res.put("success", result > 0);
		if (result > 0) {
			res.put("replyList", bService.selectReplyList(boardNo));
		} else {
			res.put("message", "본인이 작성한 댓글만 삭제할 수 있습니다.");
		}
		return res;
	}

	@GetMapping("write")
	public String writeForm(HttpSession session, Model model, RedirectAttributes ra) {
		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null) {
			return "redirect:/member/logIn";
		}
		Sanction sanction = bService.selectActiveSanction(loginUser.getMemberNo());
		if (sanction != null) {
			ra.addFlashAttribute("sanctionMsg", sanctionMessage(sanction, "게시글을 작성할"));
			return "redirect:/board/list";
		}
		boolean isAdmin = "ADMIN".equalsIgnoreCase(loginUser.getMemberRole());
		model.addAttribute("isAdmin", isAdmin);
		return "write";
	}

	@PostMapping("write")
	public String writeBoard(
			@ModelAttribute Board board,
			@RequestParam(value = "files", required = false) List<MultipartFile> files,
			HttpSession session,
			RedirectAttributes ra) throws IOException {

		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null) {
			return "redirect:/member/logIn";
		}
		Sanction sanction = bService.selectActiveSanction(loginUser.getMemberNo());
		if (sanction != null) {
			ra.addFlashAttribute("sanctionMsg", sanctionMessage(sanction, "게시글을 작성할"));
			return "redirect:/board/list";
		}

		boolean isAdmin = "ADMIN".equalsIgnoreCase(loginUser.getMemberRole());

		if (!isAdmin) {
			if (board.getCategoryNo() == 1) {
				// 화면에서 공지 옵션을 숨겼지만 우회 요청이 오면 작성 내용을 잃지 않도록 폼으로 되돌리며 안내합니다.
				ra.addFlashAttribute("errorMsg", "공지 카테고리는 관리자만 작성할 수 있습니다. 다른 카테고리를 선택해 주세요.");
				ra.addFlashAttribute("formCategoryNo", board.getCategoryNo());
				ra.addFlashAttribute("formTitle", board.getBoardTitle());
				ra.addFlashAttribute("formContent", board.getBoardContent());
				return "redirect:/board/write";
			}
			board.setIsNotice("N");
		} else {
			if (board.getCategoryNo() == 1) {
				board.setIsNotice("Y");
			} else {
				board.setIsNotice("N");
			}
		}

		board.setMemberNo(loginUser.getMemberNo());
		if (board.getAllowComment() == null) {
			board.setAllowComment("N");
		}

		List<Attachment> attList = new ArrayList<>();
		List<String> rejectedNames = new ArrayList<>();
		if (files != null) {
			File dir = new File(uploadDir);
			if (!dir.exists()) {
				dir.mkdirs();
			}

			for (MultipartFile file : files) {
				if (file != null && !file.isEmpty()) {
					String originalName = file.getOriginalFilename();
					String ext = extractExtension(originalName);
					if (!ALLOWED_FILE_EXTENSIONS.contains(ext)) {
						rejectedNames.add(originalName == null ? "(이름 없음)" : originalName);
						continue;
					}
					String changeName = UUID.randomUUID().toString() + "." + ext;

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
		if (!rejectedNames.isEmpty()) {
			ra.addFlashAttribute("errorMsg", "보안상 업로드할 수 없는 확장자라 제외한 파일이 있습니다: " + String.join(", ", rejectedNames));
		}
		return "redirect:/board/detail?boardNo=" + board.getBoardNo();
	}

	@GetMapping("edit")
	public String editForm(@RequestParam("boardNo") long boardNo, HttpSession session, Model model, RedirectAttributes ra) {
		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null) {
			return "redirect:/member/logIn";
		}

		Sanction sanction = bService.selectActiveSanction(loginUser.getMemberNo());
		if (sanction != null) {
			ra.addFlashAttribute("sanctionMsg", sanctionMessage(sanction, "게시글을 수정할"));
			return "redirect:/board/list";
		}

		Board board = bService.selectBoardOne(boardNo);
		if (board == null) {
			ra.addFlashAttribute("errorMsg", "삭제되었거나 존재하지 않는 게시글입니다.");
			return "redirect:/board/list";
		}
		if (board.getMemberNo() != loginUser.getMemberNo()) {
			ra.addFlashAttribute("errorMsg", "본인이 작성한 글만 수정할 수 있습니다.");
			ra.addAttribute("boardNo", boardNo);
			return "redirect:/board/detail";
		}

		List<Attachment> attList = bService.selectAttachmentList(boardNo);
		boolean isAdmin = "ADMIN".equalsIgnoreCase(loginUser.getMemberRole());

		model.addAttribute("board", board);
		model.addAttribute("attList", attList);
		model.addAttribute("isAdmin", isAdmin);
		return "edit";
	}

	@PostMapping("update")
	public String updateBoard(
			@ModelAttribute Board board,
			@RequestParam(value = "deleteFileNos", required = false) List<Long> deleteFileNos,
			@RequestParam(value = "files", required = false) List<MultipartFile> files,
			HttpSession session,
			RedirectAttributes ra) throws IOException {

		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null) {
			return "redirect:/member/logIn";
		}

		// 작성자 본인이라도 정지·차단 중이면 수정할 수 없도록 글쓰기와 같은 기준을 적용합니다.
		Sanction sanction = bService.selectActiveSanction(loginUser.getMemberNo());
		if (sanction != null) {
			ra.addFlashAttribute("sanctionMsg", sanctionMessage(sanction, "게시글을 수정할"));
			ra.addAttribute("boardNo", board.getBoardNo());
			return "redirect:/board/detail";
		}

		Board origin = bService.selectBoardOne(board.getBoardNo());
		if (origin == null) {
			ra.addFlashAttribute("errorMsg", "삭제되었거나 존재하지 않는 게시글입니다.");
			return "redirect:/board/list";
		}
		if (origin.getMemberNo() != loginUser.getMemberNo()) {
			ra.addFlashAttribute("errorMsg", "본인이 작성한 글만 수정할 수 있습니다.");
			ra.addAttribute("boardNo", board.getBoardNo());
			return "redirect:/board/detail";
		}

		boolean isAdmin = "ADMIN".equalsIgnoreCase(loginUser.getMemberRole());
		if (!isAdmin) {
			if (board.getCategoryNo() == 1) {
				ra.addFlashAttribute("errorMsg", "공지 카테고리는 관리자만 지정할 수 있습니다.");
				ra.addAttribute("boardNo", board.getBoardNo());
				return "redirect:/board/detail";
			}
			board.setIsNotice("N");
		} else {
			if (board.getCategoryNo() == 1) {
				board.setIsNotice("Y");
			} else {
				board.setIsNotice("N");
			}
		}

		if (board.getAllowComment() == null) {
			board.setAllowComment("N");
		}

		List<Attachment> newAttList = new ArrayList<>();
		List<String> rejectedNames = new ArrayList<>();
		if (files != null) {
			File dir = new File(uploadDir);
			if (!dir.exists()) {
				dir.mkdirs();
			}

			for (MultipartFile file : files) {
				if (file != null && !file.isEmpty()) {
					String originalName = file.getOriginalFilename();
					String ext = extractExtension(originalName);
					if (!ALLOWED_FILE_EXTENSIONS.contains(ext)) {
						rejectedNames.add(originalName == null ? "(이름 없음)" : originalName);
						continue;
					}
					String changeName = UUID.randomUUID().toString() + "." + ext;

					file.transferTo(new File(dir, changeName));

					Attachment att = new Attachment();
					att.setOriginalName(originalName);
					att.setChangeName(changeName);
					att.setFilePath(uploadDir);
					newAttList.add(att);
				}
			}
		}

		bService.updateBoard(board, deleteFileNos, newAttList);
		if (!rejectedNames.isEmpty()) {
			ra.addFlashAttribute("errorMsg", "보안상 업로드할 수 없는 확장자라 제외한 파일이 있습니다: " + String.join(", ", rejectedNames));
		}
		ra.addAttribute("boardNo", board.getBoardNo());
		return "redirect:/board/detail";
	}

	@PostMapping("delete")
	public String deleteBoard(@RequestParam("boardNo") long boardNo, HttpSession session, RedirectAttributes ra) {
		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null) {
			return "redirect:/member/logIn";
		}

		Board origin = bService.selectBoardOne(boardNo);
		if (origin == null) {
			ra.addFlashAttribute("errorMsg", "이미 삭제되었거나 존재하지 않는 게시글입니다.");
			return "redirect:/board/list";
		}

		boolean isWriter = origin.getMemberNo() == loginUser.getMemberNo();
		boolean isAdmin = "ADMIN".equalsIgnoreCase(loginUser.getMemberRole());
		if (!isWriter && !isAdmin) {
			ra.addFlashAttribute("errorMsg", "본인이 작성한 글 또는 관리자만 삭제할 수 있습니다.");
			ra.addAttribute("boardNo", boardNo);
			return "redirect:/board/detail";
		}

		bService.deleteBoard(boardNo);
		return "redirect:/board/list";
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
				.header("X-Content-Type-Options", "nosniff")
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
				.header("X-Content-Type-Options", "nosniff")
				.body(resource);
	}

	@GetMapping("admin")
	public String adminBoardList(
			@RequestParam(value = "status", defaultValue = "ALL") String status,
			@RequestParam(value = "notice", defaultValue = "ALL") String notice,
			@RequestParam(value = "categoryNo", defaultValue = "0") int categoryNo,
			@RequestParam(value = "condition", required = false) String condition,
			@RequestParam(value = "keyword", required = false) String keyword,
			@RequestParam(value = "page", defaultValue = "1") int page,
			HttpSession session,
			Model model) {

		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null || !"ADMIN".equalsIgnoreCase(loginUser.getMemberRole())) {
			return "redirect:/board/list";
		}

		int boardLimit = 15;
		int pageLimit = 5;

		int totalCount = bService.selectAdminBoardCount(status, notice, categoryNo, condition, keyword);
		int maxPage = Math.max(1, (int) Math.ceil((double) totalCount / boardLimit));
		if (page < 1) page = 1;
		if (page > maxPage) page = maxPage;

		int startRow = (page - 1) * boardLimit + 1;
		int endRow = page * boardLimit;

		int startPage = ((page - 1) / pageLimit) * pageLimit + 1;
		int endPage = Math.min(startPage + pageLimit - 1, maxPage);

		List<Board> list = bService.selectAdminBoardList(status, notice, categoryNo, condition, keyword, startRow, endRow);

		model.addAttribute("list", list);
		model.addAttribute("totalCount", totalCount);
		model.addAttribute("status", status);
		model.addAttribute("notice", notice);
		model.addAttribute("categoryNo", categoryNo);
		model.addAttribute("condition", condition);
		model.addAttribute("keyword", keyword);
		model.addAttribute("currentPage", page);
		model.addAttribute("maxPage", maxPage);
		model.addAttribute("startPage", startPage);
		model.addAttribute("endPage", endPage);

		return "adminBoard";
	}

	@PostMapping("admin/notice")
	@ResponseBody
	public Map<String, Object> toggleNotice(
			@RequestParam("boardNo") long boardNo,
			@RequestParam("isNotice") String isNotice,
			HttpSession session) {

		Map<String, Object> res = new HashMap<>();
		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null || !"ADMIN".equalsIgnoreCase(loginUser.getMemberRole())) {
			res.put("success", false);
			res.put("message", "관리자 권한이 필요합니다.");
			return res;
		}

		String targetNotice = "Y".equalsIgnoreCase(isNotice) ? "Y" : "N";
		int result = bService.updateBoardNotice(boardNo, targetNotice);
		res.put("success", result > 0);
		res.put("isNotice", targetNotice);
		return res;
	}

	@PostMapping("admin/status")
	@ResponseBody
	public Map<String, Object> updateAdminBoardStatus(
			@RequestParam("boardNos") List<Long> boardNos,
			@RequestParam("boardStatus") String boardStatus,
			HttpSession session) {

		Map<String, Object> res = new HashMap<>();
		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null || !"ADMIN".equalsIgnoreCase(loginUser.getMemberRole())) {
			res.put("success", false);
			res.put("message", "관리자 권한이 필요합니다.");
			return res;
		}

		String targetStatus = "N".equalsIgnoreCase(boardStatus) ? "N" : "Y";
		int count = bService.bulkUpdateBoardStatus(boardNos, targetStatus);
		res.put("success", count > 0);
		res.put("count", count);
		return res;
	}
	
	@GetMapping("admin/reply")
	public String adminReplyList(
			@RequestParam(value = "status", defaultValue = "ALL") String status,
			@RequestParam(value = "allowComment", defaultValue = "ALL") String allowComment,
			@RequestParam(value = "condition", required = false) String condition,
			@RequestParam(value = "keyword", required = false) String keyword,
			@RequestParam(value = "page", defaultValue = "1") int page,
			HttpSession session,
			Model model) {

		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null || !"ADMIN".equalsIgnoreCase(loginUser.getMemberRole())) {
			return "redirect:/board/list";
		}

		int boardLimit = 15;
		int pageLimit = 5;

		int totalCount = bService.selectAdminReplyCount(status, allowComment, condition, keyword);
		int maxPage = Math.max(1, (int) Math.ceil((double) totalCount / boardLimit));
		if (page < 1) page = 1;
		if (page > maxPage) page = maxPage;

		int startRow = (page - 1) * boardLimit + 1;
		int endRow = page * boardLimit;

		int startPage = ((page - 1) / pageLimit) * pageLimit + 1;
		int endPage = Math.min(startPage + pageLimit - 1, maxPage);

		List<Reply> list = bService.selectAdminReplyList(status, allowComment, condition, keyword, startRow, endRow);

		model.addAttribute("list", list);
		model.addAttribute("totalCount", totalCount);
		model.addAttribute("status", status);
		model.addAttribute("allowComment", allowComment);
		model.addAttribute("condition", condition);
		model.addAttribute("keyword", keyword);
		model.addAttribute("currentPage", page);
		model.addAttribute("maxPage", maxPage);
		model.addAttribute("startPage", startPage);
		model.addAttribute("endPage", endPage);

		return "adminReply";
	}

	@PostMapping("admin/reply/status")
	@ResponseBody
	public Map<String, Object> updateAdminReplyStatus(
			@RequestParam("replyNos") List<Long> replyNos,
			@RequestParam("replyStatus") String replyStatus,
			HttpSession session) {

		Map<String, Object> res = new HashMap<>();
		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null || !"ADMIN".equalsIgnoreCase(loginUser.getMemberRole())) {
			res.put("success", false);
			res.put("message", "관리자 권한이 필요합니다.");
			return res;
		}

		String targetStatus = "N".equalsIgnoreCase(replyStatus) ? "N" : "Y";
		int count = bService.bulkUpdateReplyStatus(replyNos, targetStatus);
		res.put("success", count > 0);
		res.put("count", count);
		return res;
	}

	@PostMapping("admin/allow-comment")
	@ResponseBody
	public Map<String, Object> toggleAllowComment(
			@RequestParam("boardNo") long boardNo,
			@RequestParam("allowComment") String allowComment,
			HttpSession session) {

		Map<String, Object> res = new HashMap<>();
		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null || !"ADMIN".equalsIgnoreCase(loginUser.getMemberRole())) {
			res.put("success", false);
			res.put("message", "관리자 권한이 필요합니다.");
			return res;
		}

		String targetAllow = "N".equalsIgnoreCase(allowComment) ? "N" : "Y";
		int result = bService.updateBoardAllowComment(boardNo, targetAllow);
		res.put("success", result > 0);
		res.put("allowComment", targetAllow);
		return res;
	}

	@GetMapping("admin/report")
	public String adminReportList(
			@RequestParam(value = "tab", defaultValue = "report") String tab,
			@RequestParam(value = "status", defaultValue = "ALL") String status,
			@RequestParam(value = "targetType", defaultValue = "ALL") String targetType,
			@RequestParam(value = "sanctionType", defaultValue = "ALL") String sanctionType,
			@RequestParam(value = "condition", required = false) String condition,
			@RequestParam(value = "keyword", required = false) String keyword,
			@RequestParam(value = "page", defaultValue = "1") int page,
			HttpSession session,
			Model model) {

		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null || !"ADMIN".equalsIgnoreCase(loginUser.getMemberRole())) {
			return "redirect:/board/list";
		}

		int boardLimit = 15;
		int pageLimit = 5;
		boolean memberTab = "member".equals(tab);
		int rowLimit = memberTab ? 10 : boardLimit;
		int totalCount;
		if (memberTab) {
			totalCount = bService.selectAdminMemberCount(status, keyword);
		} else if ("sanction".equals(tab)) {
			totalCount = bService.selectAdminSanctionCount(sanctionType, keyword);
		} else {
			totalCount = bService.selectAdminReportCount(status, targetType, condition, keyword);
		}

		int maxPage = Math.max(1, (int) Math.ceil((double) totalCount / rowLimit));
		if (page < 1) page = 1;
		if (page > maxPage) page = maxPage;

		int startRow = (page - 1) * rowLimit + 1;
		int endRow = page * rowLimit;
		int startPage = ((page - 1) / pageLimit) * pageLimit + 1;
		int endPage = Math.min(startPage + pageLimit - 1, maxPage);

		if (memberTab) {
			model.addAttribute("memberList", bService.selectAdminMemberList(status, keyword, startRow, endRow));
		} else if ("sanction".equals(tab)) {
			model.addAttribute("sanctionList", bService.selectAdminSanctionList(sanctionType, keyword, startRow, endRow));
		} else {
			model.addAttribute("reportList", bService.selectAdminReportList(status, targetType, condition, keyword, startRow, endRow));
		}

		model.addAttribute("tab", tab);
		model.addAttribute("totalCount", totalCount);
		model.addAttribute("status", status);
		model.addAttribute("targetType", targetType);
		model.addAttribute("sanctionType", sanctionType);
		model.addAttribute("condition", condition);
		model.addAttribute("keyword", keyword);
		model.addAttribute("currentPage", page);
		model.addAttribute("maxPage", maxPage);
		model.addAttribute("startPage", startPage);
		model.addAttribute("endPage", endPage);

		return "adminReport";
	}

	@PostMapping("admin/report/process")
	@ResponseBody
	public Map<String, Object> processReport(
			@RequestParam("reportNo") long reportNo,
			@RequestParam("reportStatus") String reportStatus,
			@RequestParam(value = "hideTarget", defaultValue = "false") boolean hideTarget,
			@RequestParam(value = "sanctionType", defaultValue = "NONE") String sanctionType,
			@RequestParam(value = "sanctionReason", required = false) String sanctionReason,
			@RequestParam(value = "days", required = false) Integer days,
			HttpSession session) {

		Map<String, Object> res = new HashMap<>();
		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null || !"ADMIN".equalsIgnoreCase(loginUser.getMemberRole())) {
			res.put("success", false);
			res.put("message", "관리자 권한이 필요합니다.");
			return res;
		}

		String targetStatus = "REJECTED".equalsIgnoreCase(reportStatus) ? "REJECTED" : "RESOLVED";
		Report report = bService.selectReportDetail(reportNo);
		if (report == null) {
			res.put("success", false);
			res.put("message", "신고 내역을 찾을 수 없습니다.");
			return res;
		}
		// 이미 처리(처리완료·반려)된 신고는 다시 처리하지 못하게 서버에서 막습니다.
		if (!"PENDING".equals(report.getReportStatus())) {
			res.put("success", false);
			res.put("message", "이미 처리된 신고입니다. 새로고침 후 상태를 확인해 주세요.");
			return res;
		}

		// 제재 종류는 직접 제재와 같은 목록만 허용합니다. (화면은 기간 정지를 '정지' + 3/7/30일로 보냅니다)
		String applySanction = sanctionType;
		String sanctionNotice = null;
		if (!"REJECTED".equals(targetStatus) && sanctionType != null && !"NONE".equals(sanctionType)) {
			if (!isProcessSanctionType(sanctionType, days)) {
				res.put("success", false);
				res.put("message", "제재 종류가 올바르지 않습니다.");
				return res;
			}
			// 관리자 계정은 신고 처리 경로에서도 절대 제재하지 않습니다. (신고 상태만 처리)
			Sanction targetMember = bService.selectMemberForSanction(report.getTargetMemberNo());
			if (targetMember != null && "ADMIN".equalsIgnoreCase(targetMember.getMemberRole())) {
				applySanction = "NONE";
				sanctionNotice = "관리자 계정은 제재할 수 없어 신고 상태만 처리했습니다.";
			}
		}

		boolean ok = bService.processReport(reportNo, targetStatus, hideTarget, applySanction, sanctionReason, days);
		res.put("success", ok);
		if (!ok) {
			res.put("message", "처리에 실패했습니다. 이미 처리된 신고인지 확인해 주세요.");
		} else if (sanctionNotice != null) {
			res.put("message", sanctionNotice);
		}
		return res;
	}

	@PostMapping("admin/sanction/release")
	@ResponseBody
	public Map<String, Object> releaseSanction(
			@RequestParam("sanctionNo") long sanctionNo,
			@RequestParam("memberNo") int memberNo,
			HttpSession session) {

		Map<String, Object> res = new HashMap<>();
		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null || !"ADMIN".equalsIgnoreCase(loginUser.getMemberRole())) {
			res.put("success", false);
			res.put("message", "관리자 권한이 필요합니다.");
			return res;
		}

		res.put("success", bService.releaseSanction(sanctionNo, memberNo));
		return res;
	}

	/** 관리자 '회원 관리' 탭에서 신고 없이 회원을 바로 제재합니다. */
	@PostMapping("admin/member/sanction")
	@ResponseBody
	public Map<String, Object> sanctionMember(
			@RequestParam("memberNo") int memberNo,
			@RequestParam("sanctionType") String sanctionType,
			@RequestParam(value = "sanctionReason", required = false) String sanctionReason,
			HttpSession session) {

		Map<String, Object> res = new HashMap<>();
		Member loginUser = (Member) session.getAttribute("loginUser");
		if (loginUser == null || !"ADMIN".equalsIgnoreCase(loginUser.getMemberRole())) {
			res.put("success", false);
			res.put("message", "관리자 권한이 필요합니다.");
			return res;
		}

		if (!MEMBER_SANCTION_TYPES.contains(sanctionType)) {
			res.put("success", false);
			res.put("message", "제재 종류가 올바르지 않습니다.");
			return res;
		}

		Sanction target = bService.selectMemberForSanction(memberNo);
		if (target == null) {
			res.put("success", false);
			res.put("message", "회원을 찾을 수 없습니다.");
			return res;
		}
		// 관리자 계정은 관리자끼리도 제재할 수 없게 막습니다.
		if ("ADMIN".equalsIgnoreCase(target.getMemberRole())) {
			res.put("success", false);
			res.put("message", "관리자 계정은 제재할 수 없습니다.");
			return res;
		}
		if (!"Y".equals(target.getMemberStatus())) {
			res.put("success", false);
			res.put("message", "탈퇴한 회원은 제재할 수 없습니다.");
			return res;
		}

		boolean ok = bService.sanctionMember(memberNo, sanctionType, sanctionReason);
		res.put("success", ok);
		if (!ok) {
			res.put("message", "제재 처리에 실패했습니다. 잠시 후 다시 시도해 주세요.");
		}
		return res;
	}

	/** 신고 처리에서 허용하는 제재 종류인지 확인합니다. 화면이 보내는 '정지' + 3/7/30일은 기간 정지로 인정합니다. */
	private static boolean isProcessSanctionType(String sanctionType, Integer days) {
		if (MEMBER_SANCTION_TYPES.contains(sanctionType)) return true;
		return "정지".equals(sanctionType) && days != null && (days == 3 || days == 7 || days == 30);
	}

	/** 파일명에서 소문자 확장자를 뽑습니다. 확장자가 없으면 빈 문자열을 돌려줍니다. */
	private String extractExtension(String fileName) {
		if (fileName == null) return "";
		int idx = fileName.lastIndexOf('.');
		if (idx < 0 || idx == fileName.length() - 1) return "";
		return fileName.substring(idx + 1).toLowerCase();
	}

	/** 정지·차단 회원 안내 문구를 한 곳에서 만듭니다. action은 '게시글을 작성할'처럼 ' 수 없습니다' 앞에 붙는 말입니다. */
	private String sanctionMessage(Sanction sanction, String action) {
		if (sanction == null) return null;
		return "영구 차단".equals(sanction.getSanctionType())
				? "영구 차단된 회원은 " + action + " 수 없습니다."
				: "정지된 회원은 " + action + " 수 없습니다. (해제일: " + sanction.getEndAt() + ")";
	}
}
