package kh.carbonvision.board.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import kh.carbonvision.board.vo.Attachment;
import kh.carbonvision.board.vo.Board;
import kh.carbonvision.board.vo.Reply;
import kh.carbonvision.board.vo.Report;
import kh.carbonvision.board.vo.Sanction;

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
		@Param("keyword") String keyword,
		@Param("writerNo") Integer writerNo
	);

	List<Board> selectBoardList(
		@Param("categoryNo") int categoryNo,
		@Param("condition") String condition,
		@Param("keyword") String keyword,
		@Param("sort") String sort,
		@Param("startRow") int startRow,
		@Param("endRow") int endRow,
		@Param("writerNo") Integer writerNo
	);

	List<Board> selectBestBoardList();
	int checkBoardLike(@Param("boardNo") long boardNo, @Param("memberNo") int memberNo);
	int insertBoardLike(@Param("boardNo") long boardNo, @Param("memberNo") int memberNo);
	int deleteBoardLike(@Param("boardNo") long boardNo, @Param("memberNo") int memberNo);
	int selectLikeCount(long boardNo);

	int checkBoardScrap(@Param("boardNo") long boardNo, @Param("memberNo") int memberNo);
	int insertBoardScrap(@Param("boardNo") long boardNo, @Param("memberNo") int memberNo);
	int deleteBoardScrap(@Param("boardNo") long boardNo, @Param("memberNo") int memberNo);
	List<Board> selectScrapBoardList(int memberNo);
	int selectScrapCount(int memberNo);
	List<Board> selectScrapList(
		@Param("memberNo") int memberNo,
		@Param("startRow") int startRow,
		@Param("endRow") int endRow
	);

	int checkReport(@Param("memberNo") int memberNo, @Param("targetType") String targetType, @Param("targetNo") long targetNo);
	Report selectReportTarget(@Param("targetType") String targetType, @Param("targetNo") long targetNo);
	int insertReport(Report report);

	List<Reply> selectReplyList(long boardNo);
	int selectReplyCount(long boardNo);
	List<Reply> selectReplyPageList(
		@Param("boardNo") long boardNo,
		@Param("startRow") int startRow,
		@Param("endRow") int endRow
	);
	int insertReply(Reply reply);
	int updateReply(@Param("replyNo") long replyNo, @Param("memberNo") int memberNo, @Param("replyContent") String replyContent);
	int deleteReply(@Param("replyNo") long replyNo, @Param("memberNo") int memberNo);
	int deleteReplyByAdmin(long replyNo);

	int updateBoard(Board board);
	int deleteAttachment(@Param("fileNo") long fileNo, @Param("boardNo") long boardNo);
	int deleteBoard(@Param("boardNo") long boardNo);
	int deleteBoardAttachments(@Param("boardNo") long boardNo);

	int selectAdminBoardCount(
		@Param("status") String status,
		@Param("notice") String notice,
		@Param("categoryNo") int categoryNo,
		@Param("condition") String condition,
		@Param("keyword") String keyword
	);

	List<Board> selectAdminBoardList(
		@Param("status") String status,
		@Param("notice") String notice,
		@Param("categoryNo") int categoryNo,
		@Param("condition") String condition,
		@Param("keyword") String keyword,
		@Param("startRow") int startRow,
		@Param("endRow") int endRow
	);

	int updateBoardNotice(@Param("boardNo") long boardNo, @Param("isNotice") String isNotice, @Param("restoreCategoryNo") int restoreCategoryNo);
	int updateBoardStatus(@Param("boardNo") long boardNo, @Param("boardStatus") String boardStatus);
	int updateBoardAttachmentsStatus(@Param("boardNo") long boardNo, @Param("fileStatus") String fileStatus);
	
	int selectAdminReplyCount(
			@Param("status") String status,
			@Param("allowComment") String allowComment,
			@Param("condition") String condition,
			@Param("keyword") String keyword
		);

		List<Reply> selectAdminReplyList(
			@Param("status") String status,
			@Param("allowComment") String allowComment,
			@Param("condition") String condition,
			@Param("keyword") String keyword,
			@Param("startRow") int startRow,
			@Param("endRow") int endRow
		);

		int updateReplyStatus(@Param("replyNo") long replyNo, @Param("replyStatus") String replyStatus);
		int updateBoardAllowComment(@Param("boardNo") long boardNo, @Param("allowComment") String allowComment);
		
		Sanction selectActiveSanction(int memberNo);

		int selectAdminReportCount(
			@Param("status") String status,
			@Param("targetType") String targetType,
			@Param("condition") String condition,
			@Param("keyword") String keyword
		);

		List<Report> selectAdminReportList(
			@Param("status") String status,
			@Param("targetType") String targetType,
			@Param("condition") String condition,
			@Param("keyword") String keyword,
			@Param("startRow") int startRow,
			@Param("endRow") int endRow
		);

		Report selectReportDetail(long reportNo);
		int updateReportStatus(@Param("reportNo") long reportNo, @Param("reportStatus") String reportStatus);
		int insertSanction(
			@Param("reportNo") long reportNo,
			@Param("memberNo") int memberNo,
			@Param("sanctionType") String sanctionType,
			@Param("sanctionReason") String sanctionReason,
			@Param("days") Integer days
		);
		int updateMemberSuspendEndDate(@Param("memberNo") int memberNo, @Param("days") Integer days, @Param("permanent") boolean permanent);

		int selectAdminSanctionCount(@Param("sanctionType") String sanctionType, @Param("keyword") String keyword);
		List<Sanction> selectAdminSanctionList(
			@Param("sanctionType") String sanctionType,
			@Param("keyword") String keyword,
			@Param("startRow") int startRow,
			@Param("endRow") int endRow
		);
		int releaseSanction(long sanctionNo);
		int countActiveSanctions(@Param("memberNo") int memberNo);
		int clearMemberSuspendEndDate(int memberNo);

		int selectAdminMemberCount(
			@Param("status") String status,
			@Param("keyword") String keyword
		);

		List<Sanction> selectAdminMemberList(
			@Param("status") String status,
			@Param("keyword") String keyword,
			@Param("startRow") int startRow,
			@Param("endRow") int endRow
		);

		Sanction selectMemberForSanction(@Param("memberNo") int memberNo);

	String selectMemberTier(int memberNo);

	Map<String, Object> selectWriterProfile(int memberNo);

}