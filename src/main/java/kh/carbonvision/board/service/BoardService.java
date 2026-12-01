package kh.carbonvision.board.service;

import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import kh.carbonvision.board.mapper.BoardMapper;
import kh.carbonvision.board.vo.Board;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BoardService {

	private final BoardMapper bMapper;

	public List<Board> selectBoardList(Map<String, Object> params) {
		return bMapper.selectBoardList(params);
	}
}