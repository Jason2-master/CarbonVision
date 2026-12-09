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
import kh.carbonvision.board.vo.Sanction;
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
		return selectBoardCount(categoryNo, condition, keyword, null);
	}

	public int selectBoardCount(int categoryNo, String condition, String keyword, Integer writerNo) {
		return bMapper.selectBoardCount(categoryNo, condition, keyword, writerNo);
	}

	public List<Board> selectBoardList(int categoryNo, String condition, String keyword, String sort, int startRow, int endRow) {
		return selectBoardList(categoryNo, condition, keyword, sort, startRow, endRow, null);
	}

	public List<Board> selectBoardList(int categoryNo, String condition, String keyword, String sort, int startRow, int endRow, Integer writerNo) {
		return bMapper.selectBoardList(categoryNo, condition, keyword, sort, startRow, endRow, writerNo);
	}

	public List<Board> selectBestBoardList() {
		return bMapper.selectBestBoardList();
	}

	public boolean isLiked(long boardNo, int memberNo) {
		return bMapper.checkBoardLike(boardNo, memberNo) > 0;
	}

	@Transactional
	public Map<String, Object> toggleLike(long boardNo, int memberNo) {
		Map<String, Object> result = new HashMap<>();
		if (bMapper.selectBoardDetail(boardNo) == null) {
			result.put("success", false);
			result.put("message", "삭제되었거나 존재하지 않는 게시글입니다.");
			return result;
		}
		boolean liked;
		if (bMapper.checkBoardLike(boardNo, memberNo) > 0) {
			bMapper.deleteBoardLike(boardNo, memberNo);
			liked = false;
		} else {
			bMapper.insertBoardLike(boardNo, memberNo);
			liked = true;
		}
		int likeCount = bMapper.selectLikeCount(boardNo);

		result.put("liked", liked);
		result.put("likeCount", likeCount);
		return result;
	}

	public boolean isScrapped(long boardNo, int memberNo) {
		return bMapper.checkBoardScrap(boardNo, memberNo) > 0;
	}

	@Transactional
	public Map<String, Object> toggleScrap(long boardNo, int memberNo) {
		Map<String, Object> result = new HashMap<>();
		if (bMapper.selectBoardDetail(boardNo) == null) {
			result.put("success", false);
			result.put("message", "삭제되었거나 존재하지 않는 게시글입니다.");
			return result;
		}
		boolean scrapped;
		if (bMapper.checkBoardScrap(boardNo, memberNo) > 0) {
			bMapper.deleteBoardScrap(boardNo, memberNo);
			scrapped = false;
		} else {
			bMapper.insertBoardScrap(boardNo, memberNo);
			scrapped = true;
		}
		result.put("scrapped", scrapped);
		return result;
	}

	public List<Board> selectScrapBoardList(int memberNo) {
		return bMapper.selectScrapBoardList(memberNo);
	}

	public int selectScrapCount(int memberNo) {
		return bMapper.selectScrapCount(memberNo);
	}

	public List<Board> selectScrapList(int memberNo, int startRow, int endRow) {
		return bMapper.selectScrapList(memberNo, startRow, endRow);
	}

	public List<Reply> selectReplyList(long boardNo) {
		return bMapper.selectReplyList(boardNo);
	}

	public int selectReplyCount(long boardNo) {
		return bMapper.selectReplyCount(boardNo);
	}

	public List<Reply> selectReplyPageList(long boardNo, int startRow, int endRow) {
		return bMapper.selectReplyPageList(boardNo, startRow, endRow);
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

	public Report selectReportTarget(String targetType, long targetNo) {
		return bMapper.selectReportTarget(targetType, targetNo);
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
		return updateBoardNotice(boardNo, isNotice, 2);
	}

	public int updateBoardNotice(long boardNo, String isNotice, int restoreCategoryNo) {
		int targetCategory = (restoreCategoryNo == 3 || restoreCategoryNo == 4) ? restoreCategoryNo : 2;
		return bMapper.updateBoardNotice(boardNo, isNotice, targetCategory);
	}

	@Transactional
	public int bulkUpdateBoardStatus(List<Long> boardNos, String boardStatus) {
		int count = 0;
		if (boardNos != null) {
			for (Long boardNo : boardNos) {
				if (boardNo != null) {
					int result = bMapper.updateBoardStatus(boardNo, boardStatus);
					if (result > 0 && "Y".equals(boardStatus)) {
						bMapper.updateBoardAttachmentsStatus(boardNo, "Y");
					}
					if (result > 0 && "P".equals(boardStatus)) {
						bMapper.updateBoardAttachmentsStatus(boardNo, "N");
					}
					count += result;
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
	
	public Sanction selectActiveSanction(int memberNo) {
		return bMapper.selectActiveSanction(memberNo);
	}

	public int selectAdminReportCount(String status, String targetType, String condition, String keyword) {
		return bMapper.selectAdminReportCount(status, targetType, condition, keyword);
	}

	public List<Report> selectAdminReportList(String status, String targetType, String condition, String keyword, int startRow, int endRow) {
		return bMapper.selectAdminReportList(status, targetType, condition, keyword, startRow, endRow);
	}

	public int selectAdminSanctionCount(String sanctionType, String keyword) {
		return bMapper.selectAdminSanctionCount(sanctionType, keyword);
	}

	public List<Sanction> selectAdminSanctionList(String sanctionType, String keyword, int startRow, int endRow) {
		return bMapper.selectAdminSanctionList(sanctionType, keyword, startRow, endRow);
	}

	public Report selectReportDetail(long reportNo) {
		return bMapper.selectReportDetail(reportNo);
	}


	public int selectAdminMemberCount(String status, String keyword) {
		return bMapper.selectAdminMemberCount(status, keyword);
	}

	public List<Sanction> selectAdminMemberList(String status, String keyword, int startRow, int endRow) {
		return bMapper.selectAdminMemberList(status, keyword, startRow, endRow);
	}

	public Sanction selectMemberForSanction(int memberNo) {
		return bMapper.selectMemberForSanction(memberNo);
	}

	@Transactional
	public boolean sanctionMember(int memberNo, String sanctionType, String sanctionReason) {
		Integer days = sanctionDays(sanctionType);
		boolean permanent = "영구 차단".equals(sanctionType);
		boolean warning = "경고".equals(sanctionType);
		if (days == null && !permanent && !warning) return false;

		String reason = (sanctionReason == null || sanctionReason.isBlank())
				? "관리자 직접 제재"
				: sanctionReason.trim();

		int result = bMapper.insertSanction(0, memberNo, sanctionType, reason, days);
		if (result == 0) return false;

		if (days != null) {
			bMapper.updateMemberSuspendEndDate(memberNo, days, false);
		} else if (permanent) {
			bMapper.updateMemberSuspendEndDate(memberNo, null, true);
		}
		return true;
	}

	private Integer sanctionDays(String sanctionType) {
		if ("3일 정지".equals(sanctionType)) return 3;
		if ("7일 정지".equals(sanctionType)) return 7;
		if ("30일 정지".equals(sanctionType)) return 30;
		return null;
	}

	private String normalizeSanctionType(String sanctionType, Integer days) {
		if (sanctionType == null) return null;
		if ("경고".equals(sanctionType) || "영구 차단".equals(sanctionType)) return sanctionType;
		if ("3일 정지".equals(sanctionType) || "7일 정지".equals(sanctionType) || "30일 정지".equals(sanctionType)) return sanctionType;
		if ("정지".equals(sanctionType) && days != null) {
			if (days == 3) return "3일 정지";
			if (days == 7) return "7일 정지";
			if (days == 30) return "30일 정지";
		}
		return null;
	}

	@Transactional
	public boolean processReport(long reportNo, String reportStatus, boolean hideTarget, String sanctionType, String sanctionReason, Integer days) {
		Report report = bMapper.selectReportDetail(reportNo);
		if (report == null) return false;

		if (!"PENDING".equals(report.getReportStatus())) return false;

		boolean rejected = "REJECTED".equals(reportStatus);
		if (!rejected && !"RESOLVED".equals(reportStatus)) return false;

		String targetSanction = null;
		Integer suspendDays = null;
		if (!rejected && sanctionType != null && !"NONE".equals(sanctionType)) {
			targetSanction = normalizeSanctionType(sanctionType, days);
			if (targetSanction == null) return false;
			suspendDays = sanctionDays(targetSanction);
		}

		if (targetSanction != null) {
			Sanction target = bMapper.selectMemberForSanction(report.getTargetMemberNo());
			if (target == null || "ADMIN".equalsIgnoreCase(target.getMemberRole())) {
				targetSanction = null;
				suspendDays = null;
			}
		}

		bMapper.updateReportStatus(reportNo, reportStatus);

		if (!rejected && hideTarget) {
			if ("BOARD".equals(report.getTargetType())) {
				bMapper.updateBoardStatus(report.getTargetNo(), "N");
			} else if ("REPLY".equals(report.getTargetType())) {
				bMapper.updateReplyStatus(report.getTargetNo(), "R");
			}
		}

		if (targetSanction != null && report.getTargetMemberNo() > 0) {
			String reason = (sanctionReason == null || sanctionReason.isBlank()) ? report.getReportReason() : sanctionReason.trim();
			bMapper.insertSanction(reportNo, report.getTargetMemberNo(), targetSanction, reason, suspendDays);

			if (suspendDays != null) {
				bMapper.updateMemberSuspendEndDate(report.getTargetMemberNo(), suspendDays, false);
			} else if ("영구 차단".equals(targetSanction)) {
				bMapper.updateMemberSuspendEndDate(report.getTargetMemberNo(), null, true);
			}
		}
		return true;
	}

	@Transactional
	public boolean releaseSanction(long sanctionNo, int memberNo) {
		int r1 = bMapper.releaseSanction(sanctionNo);
		if (r1 > 0 && bMapper.countActiveSanctions(memberNo) == 0) {
			bMapper.clearMemberSuspendEndDate(memberNo);
		}
		return r1 > 0;
	}
	public String selectMemberTier(int memberNo) {
		return bMapper.selectMemberTier(memberNo);
	}

	public Map<String, Object> selectWriterProfile(int memberNo) {
		return bMapper.selectWriterProfile(memberNo);
	}

}