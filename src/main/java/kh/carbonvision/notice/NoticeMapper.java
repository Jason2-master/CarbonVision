package kh.carbonvision.notice;

import java.util.ArrayList;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface NoticeMapper {

    ArrayList<Notice> selectNoticeList();
    Notice selectNotice(@Param("noticeNo") long noticeNo);
    int insertNotice(Notice notice);
    int updateNotice(Notice notice);
    int deleteNotice(@Param("noticeNo") long noticeNo);

}