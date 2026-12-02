package kh.carbonvision.board.service;

import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import kh.carbonvision.board.mapper.BoardMapper;
import kh.carbonvision.board.vo.Attachment;
import kh.carbonvision.board.vo.Board;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BoardService {

	private final BoardMapper bMapper;

	public List<Board> selectBoardList(Map<String, Object> params) {
		return bMapper.selectBoardList(params);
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

	public List<Board> selectBoardList(int categoryNo, String condition, String keyword, int startRow, int endRow) {
		return bMapper.selectBoardList(categoryNo, condition, keyword, startRow, endRow);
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
}