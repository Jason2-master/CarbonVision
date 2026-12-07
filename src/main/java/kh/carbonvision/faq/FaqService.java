package kh.carbonvision.faq;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FaqService {
    private final FaqMapper faqMapper;
    public List<Faq> selectFaqList(String keyword) {
        return faqMapper.selectFaqList(keyword);
    }
    public Faq selectFaqOne(long faqNo) {
        return faqMapper.selectFaqOne(faqNo);
    }
    @Transactional
    public int insertFaq(Faq faq) {
        return faqMapper.insertFaq(faq);
    }
    @Transactional
    public int updateFaq(Faq faq) {
        return faqMapper.updateFaq(faq);
    }
    @Transactional
    public int deleteFaq(long faqNo) {
        return faqMapper.deleteFaq(faqNo);
    }

}