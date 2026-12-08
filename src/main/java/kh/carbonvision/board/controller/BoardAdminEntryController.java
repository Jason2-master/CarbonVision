package kh.carbonvision.board.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BoardAdminEntryController {
	@GetMapping("/admin/board")
	public String redirectAdminBoard() {
		return "redirect:/board/admin";
	}
}
