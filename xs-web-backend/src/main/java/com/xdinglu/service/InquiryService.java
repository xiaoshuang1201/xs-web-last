package com.xdinglu.service;

import com.xdinglu.dto.InquiryRequest;
import com.xdinglu.entity.Inquiry;
import com.xdinglu.repository.InquiryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class InquiryService {

    private final InquiryRepository inquiryRepository;
    private final EmailService emailService;

    public void submit(InquiryRequest request) {
        Inquiry inquiry = Inquiry.builder()
                .name(request.getName())
                .phone(request.getPhone())
                .company(request.getCompany())
                .productModel(request.getProductModel())
                .description(request.getDescription())
                .build();

        inquiryRepository.save(inquiry);
        log.info("询价已保存: id={}, name={}", inquiry.getId(), inquiry.getName());

        try {
            emailService.sendInquiryNotification(
                    inquiry.getName(), inquiry.getPhone(), inquiry.getCompany(),
                    inquiry.getProductModel(), inquiry.getDescription());
        } catch (Exception e) {
            log.error("发送询价邮件异常: {}", e.getMessage());
        }
    }
}
