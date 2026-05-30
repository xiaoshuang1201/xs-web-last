package com.xdinglu.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.admin-email}")
    private String adminEmail;

    @Value("${app.company-name}")
    private String companyName;

    @Async
    public void sendInquiryNotification(String name, String phone, String company, String productModel, String description) {
        String subject = "【" + companyName + "】新的询价 | 来自 " + name;
        String body = buildInquiryBody(name, phone, company, productModel, description);
        send(subject, body);
    }

    @Async
    public void sendRepairNotification(String name, String phone, String deviceModel, String purchaseDate, String description) {
        String subject = "【" + companyName + "】新的报修 | 来自 " + name;
        String body = buildRepairBody(name, phone, deviceModel, purchaseDate, description);
        send(subject, body);
    }

    private void send(String subject, String body) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(adminEmail);
            helper.setSubject(subject);
            helper.setText(body, true);
            mailSender.send(message);
            log.info("邮件发送成功: {}", subject);
        } catch (MessagingException e) {
            log.error("邮件发送失败: {}", subject, e);
        }
    }

    private String buildInquiryBody(String name, String phone, String company, String productModel, String description) {
        return String.format("""
                <h3>新的询价提交</h3>
                <table border="1" cellpadding="8" cellspacing="0" style="border-collapse:collapse">
                    <tr><td><b>姓名</b></td><td>%s</td></tr>
                    <tr><td><b>电话</b></td><td>%s</td></tr>
                    <tr><td><b>公司</b></td><td>%s</td></tr>
                    <tr><td><b>关注产品</b></td><td>%s</td></tr>
                    <tr><td><b>需求描述</b></td><td>%s</td></tr>
                </table>
                """, name, phone, company != null ? company : "未填写",
                productModel != null ? productModel : "未指定", description);
    }

    private String buildRepairBody(String name, String phone, String deviceModel, String purchaseDate, String description) {
        return String.format("""
                <h3>新的报修提交</h3>
                <table border="1" cellpadding="8" cellspacing="0" style="border-collapse:collapse">
                    <tr><td><b>姓名</b></td><td>%s</td></tr>
                    <tr><td><b>电话</b></td><td>%s</td></tr>
                    <tr><td><b>设备型号</b></td><td>%s</td></tr>
                    <tr><td><b>购买日期</b></td><td>%s</td></tr>
                    <tr><td><b>故障描述</b></td><td>%s</td></tr>
                </table>
                """, name, phone, deviceModel, purchaseDate != null ? purchaseDate : "未填写", description);
    }
}
