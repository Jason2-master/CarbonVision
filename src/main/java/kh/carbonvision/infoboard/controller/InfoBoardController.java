package kh.carbonvision.infoboard.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/info-board")
public class InfoBoardController {

	@GetMapping("/list")
	public String infoBoardList() {
	    return "views/infoboard/InfoBoard";
	}
}