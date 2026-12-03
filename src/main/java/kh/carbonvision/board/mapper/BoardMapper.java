package kh.carbonvision.board.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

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

	int selectBoardCount(
			@Param("categoryNo") int categoryNo,
			@Param("condition") String condition,
			@Param("keyword") String keyword
		);

		List<Board> selectBoardList(
			@Param("categoryNo") int categoryNo,
			@Param("condition") String condition,
			@Param("keyword") String keyword,
			@Param("startRow") int startRow,
			@Param("endRow") int endRow
		);
		
		List<Board> selectBestBoardList();
		int checkBoardLike(@Param("boardNo") long boardNo, @Param("memberNo") int memberNo);
		int insertBoardLike(@Param("boardNo") long boardNo, @Param("memberNo") int memberNo);
		int deleteBoardLike(@Param("boardNo") long boardNo, @Param("memberNo") int memberNo);
		int selectLikeCount(long boardNo);

		int updateBoard(Board board);
		int deleteAttachment(@Param("fileNo") long fileNo, @Param("boardNo") long boardNo);
		int deleteBoard(@Param("boardNo") long boardNo);
		int deleteBoardAttachments(@Param("boardNo") long boardNo);
}
