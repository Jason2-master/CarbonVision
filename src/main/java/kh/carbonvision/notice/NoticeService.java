package kh.carbonvision.notice;

import java.util.ArrayList;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NoticeService {

    private final NoticeMapper mapper;
    public ArrayList<Notice> selectNoticeList() {
        return mapper.selectNoticeList();
    }

    public Notice selectNotice(long noticeNo) {
        return mapper.selectNotice(noticeNo);
    }

    @Transactional
    public int insertNotice(Notice notice) {
        return mapper.insertNotice(notice);
    }

    @Transactional
    public int updateNotice(Notice notice) {
        return mapper.updateNotice(notice);
    }

    @Transactional
    public int deleteNotice(long noticeNo) {
        return mapper.deleteNotice(noticeNo);
    }
}