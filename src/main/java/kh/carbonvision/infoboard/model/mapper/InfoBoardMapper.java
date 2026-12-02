package kh.carbonvision.infoboard.model.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import kh.carbonvision.infoboard.model.vo.Attachment;
import kh.carbonvision.infoboard.model.vo.InfoBoard;

@Mapper
public interface InfoBoardMapper {
    List<InfoBoard> selectInfoBoardList();
    InfoBoard selectInfoBoardDetail(int resourceNo);
    int updateViewCount(int resourceNo);
    int insertInfoBoard(InfoBoard board);
    int deleteInfoBoard(int resourceNo);
    int selectLastResourceNo();
    int insertAttachment(Attachment attachment);
    Attachment selectAttachmentByRef(@Param("refCategory") String refCategory, @Param("refNo") int refNo);
    int deleteAttachmentByRef(@Param("refCategory") String refCategory, @Param("refNo") int refNo);
    int updateInfoBoard(InfoBoard board);
}