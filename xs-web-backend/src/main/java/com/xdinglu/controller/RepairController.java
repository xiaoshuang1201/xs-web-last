package com.xdinglu.controller;

import com.xdinglu.dto.RepairRequest;
import com.xdinglu.service.RepairService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/repair")
@RequiredArgsConstructor
public class RepairController {

    private final RepairService repairService;

    @PostMapping
    public ResponseEntity<Map<String, String>> submit(@Valid @RequestBody RepairRequest request) {
        repairService.submit(request);
        return ResponseEntity.ok(Map.of("message", "报修提交成功！我们会在2小时内联系您。"));
    }
}
