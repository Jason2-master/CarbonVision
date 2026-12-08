package kh.carbonvision.inquiry;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface InquiryMapper {
    List<Inquiry> selectMyInquiryList(@Param("memberNo") int memberNo);
    List<Inquiry> selectAllInquiryList();
    Inquiry selectInquiryOne(@Param("inquiryNo") long inquiryNo);
    int insertInquiry(Inquiry inquiry);
    List<InquiryReply> selectReplyList(@Param("inquiryNo") long inquiryNo);
    int insertReply(InquiryReply reply);
    int updateInquiryStatus(@Param("inquiryNo") long inquiryNo);
}