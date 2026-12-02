package kh.carbonvision.infoboard.model.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import kh.carbonvision.infoboard.model.mapper.InfoBoardMapper;
import kh.carbonvision.infoboard.model.vo.Attachment;
import kh.carbonvision.infoboard.model.vo.InfoBoard;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InfoBoardService {

    private final InfoBoardMapper infoBoardMapper;

    public List<InfoBoard> selectInfoBoardList() {
        return infoBoardMapper.selectInfoBoardList();
    }

    @Transactional
    public InfoBoard selectInfoBoardDetail(int resourceNo) {
        infoBoardMapper.updateViewCount(resourceNo);
        return infoBoardMapper.selectInfoBoardDetail(resourceNo);
    }

    public InfoBoard selectInfoBoardForEdit(int resourceNo) {
        return infoBoardMapper.selectInfoBoardDetail(resourceNo);
    }

    @Transactional
    public int insertInfoBoard(InfoBoard board) {
        return infoBoardMapper.insertInfoBoard(board);
    }

    @Transactional
    public int deleteInfoBoard(int resourceNo) {
        return infoBoardMapper.deleteInfoBoard(resourceNo);
    }

    @Transactional(rollbackFor = Exception.class)
    public int insertInfoBoardWithFile(InfoBoard board, MultipartFile uploadFile) throws Exception {
        int result = infoBoardMapper.insertInfoBoard(board);
        if (result > 0 && uploadFile != null && !uploadFile.isEmpty()) {
            int savedResourceNo = infoBoardMapper.selectLastResourceNo();
            String originalName = Paths.get(uploadFile.getOriginalFilename()).getFileName().toString();
            String ext = "";
            int dotIdx = originalName.lastIndexOf('.');
            if (dotIdx > -1) {
                ext = originalName.substring(dotIdx);
            }
            String changeName = UUID.randomUUID().toString() + ext;

            Path uploadDir = Paths.get("C:/CarbonVision/uploads/infoboard");
            Files.createDirectories(uploadDir);
            Path fullPath = uploadDir.resolve(changeName);
            uploadFile.transferTo(fullPath.toFile());

            Attachment att = new Attachment();
            att.setRefCategory("INFO_BOARD");
            att.setRefNo(savedResourceNo);
            att.setOriginalName(originalName);
            att.setChangeName(changeName);
            att.setFilePath(fullPath.toString());
            att.setFileStatus("Y");

            infoBoardMapper.insertAttachment(att);
        }
        return result;
    }

    public Attachment selectAttachment(int resourceNo) {
        return infoBoardMapper.selectAttachmentByRef("INFO_BOARD", resourceNo);
    }

    @Transactional
    public int deleteInfoBoardWithFile(int resourceNo) {
        Attachment att = infoBoardMapper.selectAttachmentByRef("INFO_BOARD", resourceNo);
        infoBoardMapper.deleteAttachmentByRef("INFO_BOARD", resourceNo);
        int deleted = infoBoardMapper.deleteInfoBoard(resourceNo);
        if (att != null && att.getFilePath() != null) {
            try {
                Files.deleteIfExists(Paths.get(att.getFilePath()));
            } catch (IOException ignored) {
            }
        }
        return deleted;
    }

    @Transactional(rollbackFor = Exception.class)
    public int updateInfoBoardWithFile(InfoBoard board, MultipartFile uploadFile) throws Exception {
        int result = infoBoardMapper.updateInfoBoard(board);
        if (result > 0 && uploadFile != null && !uploadFile.isEmpty()) {
            Attachment oldAtt = infoBoardMapper.selectAttachmentByRef("INFO_BOARD", board.getResourceNo());
            infoBoardMapper.deleteAttachmentByRef("INFO_BOARD", board.getResourceNo());
            if (oldAtt != null && oldAtt.getFilePath() != null) {
                try {
                    Files.deleteIfExists(Paths.get(oldAtt.getFilePath()));
                } catch (IOException ignored) {
                }
            }

            String originalName = Paths.get(uploadFile.getOriginalFilename()).getFileName().toString();
            String ext = "";
            int dotIdx = originalName.lastIndexOf('.');
            if (dotIdx > -1) {
                ext = originalName.substring(dotIdx);
            }
            String changeName = UUID.randomUUID().toString() + ext;

            Path uploadDir = Paths.get("C:/CarbonVision/uploads/infoboard");
            Files.createDirectories(uploadDir);
            Path fullPath = uploadDir.resolve(changeName);
            uploadFile.transferTo(fullPath.toFile());

            Attachment att = new Attachment();
            att.setRefCategory("INFO_BOARD");
            att.setRefNo(board.getResourceNo());
            att.setOriginalName(originalName);
            att.setChangeName(changeName);
            att.setFilePath(fullPath.toString());
            att.setFileStatus("Y");

            infoBoardMapper.insertAttachment(att);
        }
        return result;
    }

    @Transactional
    public int deleteInfoBoardAttachment(int resourceNo) {
        Attachment oldAtt = infoBoardMapper.selectAttachmentByRef("INFO_BOARD", resourceNo);
        int deleted = infoBoardMapper.deleteAttachmentByRef("INFO_BOARD", resourceNo);
        if (oldAtt != null && oldAtt.getFilePath() != null) {
            try {
                Files.deleteIfExists(Paths.get(oldAtt.getFilePath()));
            } catch (IOException ignored) {
            }
        }
        return deleted;
    }
}