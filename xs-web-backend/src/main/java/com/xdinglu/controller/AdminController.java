package com.xdinglu.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xdinglu.config.JwtUtil;
import com.xdinglu.dto.LoginRequest;
import com.xdinglu.entity.Inquiry;
import com.xdinglu.entity.Repair;
import com.xdinglu.mapper.InquiryMapper;
import com.xdinglu.mapper.NewsMapper;
import com.xdinglu.mapper.ProductMapper;
import com.xdinglu.mapper.RepairMapper;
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
    private final InquiryMapper inquiryMapper;
    private final RepairMapper repairMapper;
    private final ProductMapper productMapper;
    private final NewsMapper newsMapper;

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
                "productCount", productMapper.selectCount(null),
                "newsCount", newsMapper.selectCount(null),
                "todayInquiryCount", inquiryMapper.selectCount(
                        Wrappers.<Inquiry>lambdaQuery()
                                .gt(Inquiry::getCreatedAt, LocalDate.now().atStartOfDay())),
                "pendingRepairCount", repairMapper.selectCount(
                        Wrappers.<Repair>lambdaQuery()
                                .eq(Repair::getStatus, "pending"))
        ));
    }

    @GetMapping("/inquiries")
    public ResponseEntity<List<Inquiry>> inquiries() {
        return ResponseEntity.ok(inquiryMapper.selectList(
                Wrappers.<Inquiry>lambdaQuery().orderByDesc(Inquiry::getCreatedAt)));
    }

    @GetMapping("/repairs")
    public ResponseEntity<List<Repair>> repairs() {
        return ResponseEntity.ok(repairMapper.selectList(
                Wrappers.<Repair>lambdaQuery().orderByDesc(Repair::getCreatedAt)));
    }
}
