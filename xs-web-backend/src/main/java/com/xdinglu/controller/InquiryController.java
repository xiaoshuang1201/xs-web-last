package com.xdinglu.controller;

import com.xdinglu.dto.InquiryRequest;
import com.xdinglu.service.InquiryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/inquiry")
@RequiredArgsConstructor
public class InquiryController {

    private final InquiryService inquiryService;

    @PostMapping
    public ResponseEntity<Map<String, String>> submit(@Valid @RequestBody InquiryRequest request) {
        inquiryService.submit(request);
        return ResponseEntity.ok(Map.of("message", "提交成功！我们会在24小时内联系您。"));
    }
}
