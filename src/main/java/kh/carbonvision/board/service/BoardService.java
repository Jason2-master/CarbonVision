package kh.carbonvision.board.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import kh.carbonvision.board.mapper.BoardMapper;
import kh.carbonvision.board.vo.Attachment;
import kh.carbonvision.board.vo.Board;
import kh.carbonvision.board.vo.Reply;
import kh.carbonvision.board.vo.Report;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BoardService {

	private final BoardMapper bMapper;

	public List<Board> selectBoardList(Map<String, Object> params) {
		return bMapper.selectBoardList(params);
	}

	public int increaseViewCount(long boardNo) {
		return bMapper.updateViewCount(boardNo);
	}

	@Transactional
	public Board selectBoardDetail(long boardNo) {
		bMapper.updateViewCount(boardNo);
		return bMapper.selectBoardDetail(boardNo);
	}

	public List<Attachment> selectAttachmentList(long boardNo) {
		return bMapper.selectAttachmentList(boardNo);
	}

	public Attachment selectAttachment(long fileNo) {
		return bMapper.selectAttachment(fileNo);
	}

	@Transactional
	public int insertBoard(Board board, List<Attachment> attList) {
		int result = bMapper.insertBoard(board);
		if (result > 0 && attList != null) {
			for (Attachment att : attList) {
				att.setRefNo(board.getBoardNo());
				bMapper.insertAttachment(att);
			}
		}
		return result;
	}

	public int selectBoardCount(int categoryNo, String condition, String keyword) {
		return bMapper.selectBoardCount(categoryNo, condition, keyword);
	}

	public List<Board> selectBoardList(int categoryNo, String condition, String keyword, String sort, int startRow, int endRow) {
		return bMapper.selectBoardList(categoryNo, condition, keyword, sort, startRow, endRow);
	}

	public List<Board> selectBestBoardList() {
		return bMapper.selectBestBoardList();
	}

	public boolean isLiked(long boardNo, int memberNo) {
		return bMapper.checkBoardLike(boardNo, memberNo) > 0;
	}

	@Transactional
	public Map<String, Object> toggleLike(long boardNo, int memberNo) {
		boolean liked;
		if (bMapper.checkBoardLike(boardNo, memberNo) > 0) {
			bMapper.deleteBoardLike(boardNo, memberNo);
			liked = false;
		} else {
			bMapper.insertBoardLike(boardNo, memberNo);
			liked = true;
		}
		int likeCount = bMapper.selectLikeCount(boardNo);

		Map<String, Object> result = new HashMap<>();
		result.put("liked", liked);
		result.put("likeCount", likeCount);
		return result;
	}

	public boolean isScrapped(long boardNo, int memberNo) {
		return bMapper.checkBoardScrap(boardNo, memberNo) > 0;
	}

	@Transactional
	public Map<String, Object> toggleScrap(long boardNo, int memberNo) {
		boolean scrapped;
		if (bMapper.checkBoardScrap(boardNo, memberNo) > 0) {
			bMapper.deleteBoardScrap(boardNo, memberNo);
			scrapped = false;
		} else {
			bMapper.insertBoardScrap(boardNo, memberNo);
			scrapped = true;
		}
		Map<String, Object> result = new HashMap<>();
		result.put("scrapped", scrapped);
		return result;
	}

	public List<Board> selectScrapBoardList(int memberNo) {
		return bMapper.selectScrapBoardList(memberNo);
	}

	public List<Reply> selectReplyList(long boardNo) {
		return bMapper.selectReplyList(boardNo);
	}

	public int insertReply(Reply reply) {
		return bMapper.insertReply(reply);
	}

	public int updateReply(long replyNo, int memberNo, String replyContent) {
		return bMapper.updateReply(replyNo, memberNo, replyContent);
	}

	public int deleteReply(long replyNo, int memberNo) {
		return bMapper.deleteReply(replyNo, memberNo);
	}

	public int deleteReplyByAdmin(long replyNo) {
		return bMapper.deleteReplyByAdmin(replyNo);
	}

	public Board selectBoardOne(long boardNo) {
		return bMapper.selectBoardDetail(boardNo);
	}

	@Transactional
	public int updateBoard(Board board, List<Long> deleteFileNos, List<Attachment> newAttList) {
		int result = bMapper.updateBoard(board);
		if (result > 0) {
			if (deleteFileNos != null) {
				for (Long fileNo : deleteFileNos) {
					if (fileNo != null) {
						bMapper.deleteAttachment(fileNo, board.getBoardNo());
					}
				}
			}
			if (newAttList != null) {
				for (Attachment att : newAttList) {
					att.setRefNo(board.getBoardNo());
					bMapper.insertAttachment(att);
				}
			}
		}
		return result;
	}

	@Transactional
	public int deleteBoard(long boardNo) {
		int result = bMapper.deleteBoard(boardNo);
		if (result > 0) {
			bMapper.deleteBoardAttachments(boardNo);
		}
		return result;
	}

	public boolean isReported(int memberNo, String targetType, long targetNo) {
		return bMapper.checkReport(memberNo, targetType, targetNo) > 0;
	}

	public int insertReport(Report report) {
		return bMapper.insertReport(report);
	}

	public int selectAdminBoardCount(String status, String notice, int categoryNo, String condition, String keyword) {
		return bMapper.selectAdminBoardCount(status, notice, categoryNo, condition, keyword);
	}

	public List<Board> selectAdminBoardList(String status, String notice, int categoryNo, String condition, String keyword, int startRow, int endRow) {
		return bMapper.selectAdminBoardList(status, notice, categoryNo, condition, keyword, startRow, endRow);
	}

	public int updateBoardNotice(long boardNo, String isNotice) {
		return bMapper.updateBoardNotice(boardNo, isNotice);
	}

	@Transactional
	public int bulkUpdateBoardStatus(List<Long> boardNos, String boardStatus) {
		int count = 0;
		if (boardNos != null) {
			for (Long boardNo : boardNos) {
				if (boardNo != null) {
					int res = bMapper.updateBoardStatus(boardNo, boardStatus);
					if (res > 0) {
						bMapper.updateBoardAttachmentsStatus(boardNo, boardStatus);
						count++;
					}
				}
			}
		}
		return count;
	}
	
	public int selectAdminReplyCount(String status, String allowComment, String condition, String keyword) {
		return bMapper.selectAdminReplyCount(status, allowComment, condition, keyword);
	}

	public List<Reply> selectAdminReplyList(String status, String allowComment, String condition, String keyword, int startRow, int endRow) {
		return bMapper.selectAdminReplyList(status, allowComment, condition, keyword, startRow, endRow);
	}

	@Transactional
	public int bulkUpdateReplyStatus(List<Long> replyNos, String replyStatus) {
		int count = 0;
		if (replyNos != null) {
			for (Long replyNo : replyNos) {
				if (replyNo != null) {
					count += bMapper.updateReplyStatus(replyNo, replyStatus);
				}
			}
		}
		return count;
	}

	public int updateBoardAllowComment(long boardNo, String allowComment) {
		return bMapper.updateBoardAllowComment(boardNo, allowComment);
	}
}