package kh.carbonvision.faq;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface FaqMapper {
    List<Faq> selectFaqList(@Param("keyword") String keyword);
    Faq selectFaqOne(@Param("faqNo") long faqNo);
    int insertFaq(Faq faq);
    int updateFaq(Faq faq);
    int deleteFaq(@Param("faqNo") long faqNo);

}