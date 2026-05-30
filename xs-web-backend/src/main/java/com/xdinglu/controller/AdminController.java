package com.xdinglu.controller;

import com.xdinglu.config.JwtUtil;
import com.xdinglu.dto.LoginRequest;
import com.xdinglu.entity.Inquiry;
import com.xdinglu.entity.Repair;
import com.xdinglu.repository.InquiryRepository;
import com.xdinglu.repository.RepairRepository;
import com.xdinglu.repository.NewsRepository;
import com.xdinglu.repository.ProductRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final JwtUtil jwtUtil;
    private final InquiryRepository inquiryRepository;
    private final RepairRepository repairRepository;
    private final ProductRepository productRepository;
    private final NewsRepository newsRepository;

    @Value("${admin.username}")
    private String adminUsername;

    @Value("${admin.password}")
    private String adminPassword;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        if (!adminUsername.equals(request.getUsername())
                || !adminPassword.equals(request.getPassword())) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "账号或密码错误"));
        }

        String token = jwtUtil.generateToken(adminUsername);
        return ResponseEntity.ok(Map.of(
                "token", token,
                "expiresIn", 7200
        ));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard() {
        return ResponseEntity.ok(Map.of(
                "productCount", productRepository.count(),
                "newsCount", newsRepository.count(),
                "todayInquiryCount", inquiryRepository.countByCreatedAtAfter(
                        LocalDate.now().atStartOfDay()),
                "pendingRepairCount", repairRepository.countByStatus("pending")
        ));
    }

    @GetMapping("/inquiries")
    public ResponseEntity<List<Inquiry>> inquiries() {
        return ResponseEntity.ok(inquiryRepository.findAllByOrderByCreatedAtDesc());
    }

    @GetMapping("/repairs")
    public ResponseEntity<List<Repair>> repairs() {
        return ResponseEntity.ok(repairRepository.findAllByOrderByCreatedAtDesc());
    }
}
