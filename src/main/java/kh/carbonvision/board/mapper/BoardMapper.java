package kh.carbonvision.board.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;

import kh.carbonvision.board.vo.Attachment;
import kh.carbonvision.board.vo.Board;

@Mapper
public interface BoardMapper {
	List<Board> selectBoardList(Map<String, Object> params);
	
	int updateViewCount(long boardNo);
	Board selectBoardDetail(long boardNo);
	List<Attachment> selectAttachmentList(long boardNo);
	Attachment selectAttachment(long fileNo);

	int insertBoard(Board board);
	int insertAttachment(Attachment att);

}