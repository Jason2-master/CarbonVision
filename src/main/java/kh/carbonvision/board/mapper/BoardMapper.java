package kh.carbonvision.board.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import kh.carbonvision.board.vo.Board;

@Mapper
public interface BoardMapper {
	List<Board> selectBoardList(Map<String, Object> params);
}