package kh.carbonvision.inquiry;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kh.carbonvision.member.model.vo.Member;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InquiryService {
    private final InquiryMapper inquiryMapper;
    public boolean isAdmin(Member loginUser) {
        return loginUser != null && "ADMIN".equals(loginUser.getMemberRole());
    }
    public List<Inquiry> selectInquiryList(Member loginUser) {
        if (loginUser == null) {
            return List.of();
        }
        if (isAdmin(loginUser)) {
            return inquiryMapper.selectAllInquiryList();
        }
        return inquiryMapper.selectMyInquiryList(loginUser.getMemberNo());
    }
    public Inquiry selectInquiryOne(long inquiryNo, Member loginUser) {
        if (loginUser == null) {
            return null;
        }
        Inquiry inquiry = inquiryMapper.selectInquiryOne(inquiryNo);
        if (inquiry == null) {
            return null;
        }
        if (isAdmin(loginUser) || inquiry.getMemberNo() == loginUser.getMemberNo()) {
            return inquiry;
        }
        return null;
    }
    @Transactional
    public int insertInquiry(Inquiry inquiry, Member loginUser) {
        if (loginUser == null) {
            return 0;
        }
        inquiry.setMemberNo(loginUser.getMemberNo());
        return inquiryMapper.insertInquiry(inquiry);
    }
    public List<InquiryReply> selectReplyList(long inquiryNo, Member loginUser) {
        if (selectInquiryOne(inquiryNo, loginUser) == null) {
            return List.of();
        }
        return inquiryMapper.selectReplyList(inquiryNo);
    }
    @Transactional
    public int insertReply(InquiryReply reply, Member loginUser) {
        if (!isAdmin(loginUser)) {
            return 0;
        }
        if (inquiryMapper.selectInquiryOne(reply.getInquiryNo()) == null) {
            return 0;
        }
        reply.setMemberNo(loginUser.getMemberNo());
        int result = inquiryMapper.insertReply(reply);
        if (result != 1) {
            throw new RuntimeException("답변 등록 실패");
        }
        int updateResult = inquiryMapper.updateInquiryStatus(reply.getInquiryNo());
        if (updateResult != 1) {
            throw new RuntimeException("문의 상태 변경 실패");
        }
        return result;
    }
}