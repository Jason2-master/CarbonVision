package kh.carbonvision.board.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import kh.carbonvision.board.service.BoardService;
import kh.carbonvision.board.vo.Board;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/board")
@RequiredArgsConstructor
public class BoardController {

	private final BoardService bService;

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
} 