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

	/* HomeController 등 기존 호출부를 위해 writerNo 없이 부르는 기존 시그니처도 유지합니다. */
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

	/** 신고 대상(글/댓글)의 작성자 번호와 상태. 대상이 없으면 null. */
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
		return bMapper.updateBoardNotice(boardNo, isNotice);
	}

	@Transactional
	public int bulkUpdateBoardStatus(List<Long> boardNos, String boardStatus) {
		int count = 0;
		if (boardNos != null) {
			for (Long boardNo : boardNos) {
				if (boardNo != null) {
					// 첨부 상태는 함께 바꾸지 않습니다. 복구할 때 작성자가 지운 첨부까지 되살아나기 때문입니다.
					// 숨김·삭제된 글의 첨부는 selectAttachment의 게시글 상태 조건으로 내려주지 않습니다.
					count += bMapper.updateBoardStatus(boardNo, boardStatus);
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

	/* ===== 관리자 '회원 관리' 탭 ===== */

	public int selectAdminMemberCount(String status, String keyword) {
		return bMapper.selectAdminMemberCount(status, keyword);
	}

	public List<Sanction> selectAdminMemberList(String status, String keyword, int startRow, int endRow) {
		return bMapper.selectAdminMemberList(status, keyword, startRow, endRow);
	}

	public Sanction selectMemberForSanction(int memberNo) {
		return bMapper.selectMemberForSanction(memberNo);
	}

	/** 신고 없이 관리자가 직접 회원을 제재합니다. (reportNo = 0 → SANCTION.REPORT_NO NULL) */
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

		// 경고는 로그인·게시글 제한이 없으므로 정지 종료일을 건드리지 않습니다.
		if (days != null) {
			bMapper.updateMemberSuspendEndDate(memberNo, days, false);
		} else if (permanent) {
			bMapper.updateMemberSuspendEndDate(memberNo, null, true);
		}
		return true;
	}

	/** '3일 정지'·'7일 정지'·'30일 정지'의 일수. 그 외 종류는 null. */
	private Integer sanctionDays(String sanctionType) {
		if ("3일 정지".equals(sanctionType)) return 3;
		if ("7일 정지".equals(sanctionType)) return 7;
		if ("30일 정지".equals(sanctionType)) return 30;
		return null;
	}

	/**
	 * 신고 처리 모달이 보내는 제재 종류를 저장용 종류로 맞춥니다.
	 * 화면은 기간 정지를 '정지' + 기간(3/7/30일)로 보내므로 '3일 정지'처럼 종류에 기간을 넣고,
	 * 허용 목록(경고·3일/7일/30일 정지·영구 차단)에 없는 값은 null을 돌려줍니다.
	 */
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

		// 이미 처리완료·반려된 신고는 다시 처리하지 않습니다. (버튼 연타로 제재가 중복 생성되는 것을 막습니다)
		if (!"PENDING".equals(report.getReportStatus())) return false;

		boolean rejected = "REJECTED".equals(reportStatus);
		if (!rejected && !"RESOLVED".equals(reportStatus)) return false;

		// 제재 종류를 먼저 검증합니다. 잘못된 값이면 신고 상태도 건드리지 않고 실패로 돌려줍니다.
		String targetSanction = null;
		Integer suspendDays = null;
		if (!rejected && sanctionType != null && !"NONE".equals(sanctionType)) {
			targetSanction = normalizeSanctionType(sanctionType, days);
			if (targetSanction == null) return false;
			suspendDays = sanctionDays(targetSanction);
		}

		// 대상이 관리자면 제재는 절대 하지 않습니다. (신고 상태만 처리하고 제재는 건너뜀)
		if (targetSanction != null) {
			Sanction target = bMapper.selectMemberForSanction(report.getTargetMemberNo());
			if (target == null || "ADMIN".equalsIgnoreCase(target.getMemberRole())) {
				targetSanction = null;
				suspendDays = null;
			}
		}

		bMapper.updateReportStatus(reportNo, reportStatus);

		// 반려는 '문제없음' 판정이므로, 요청에 숨김 값이 실려 와도 대상 숨김/제재를 실행하지 않습니다.
		if (!rejected && hideTarget) {
			if ("BOARD".equals(report.getTargetType())) {
				// 첨부 상태는 건드리지 않습니다. 글 상태만 내리면 selectAttachment가 첨부 다운로드를 막습니다.
				bMapper.updateBoardStatus(report.getTargetNo(), "N");
			} else if ("REPLY".equals(report.getTargetType())) {
				bMapper.updateReplyStatus(report.getTargetNo(), "N");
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
		// 다른 활성 정지(정지·영구 차단)가 남아 있으면 회원 정지 종료일을 지우지 않습니다.
		if (r1 > 0 && bMapper.countActiveSanctions(memberNo) == 0) {
			bMapper.clearMemberSuspendEndDate(memberNo);
		}
		return r1 > 0;
	}
	public String selectMemberTier(int memberNo) {
		return bMapper.selectMemberTier(memberNo);
	}

	/** 작성자 미니 프로필: 닉네임·티어·가입일·작성 글/댓글 수 */
	public Map<String, Object> selectWriterProfile(int memberNo) {
		return bMapper.selectWriterProfile(memberNo);
	}

}