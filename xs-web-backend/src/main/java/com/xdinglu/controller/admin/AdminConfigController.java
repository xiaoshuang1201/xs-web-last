package com.xdinglu.controller.admin;

import com.xdinglu.service.AdminConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminConfigController {

    private final AdminConfigService configService;

    @GetMapping("/prompt")
    public ResponseEntity<Map<String, String>> getPrompt() {
        String prompt = configService.get("system_prompt", "");
        return ResponseEntity.ok(Map.of("prompt", prompt));
    }

    @PutMapping("/prompt")
    public ResponseEntity<Map<String, String>> updatePrompt(@RequestBody Map<String, String> body) {
        String prompt = body.getOrDefault("prompt", "");
        configService.set("system_prompt", prompt);
        return ResponseEntity.ok(Map.of("message", "保存成功"));
    }
}
