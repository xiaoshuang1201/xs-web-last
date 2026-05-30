package com.xdinglu.controller.admin;

import com.xdinglu.dto.NewsRequest;
import com.xdinglu.entity.News;
import com.xdinglu.service.NewsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/news")
@RequiredArgsConstructor
public class AdminNewsController {

    private final NewsService newsService;

    @GetMapping
    public ResponseEntity<List<News>> list() {
        return ResponseEntity.ok(newsService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<News> detail(@PathVariable Long id) {
        return ResponseEntity.ok(newsService.findById(id));
    }

    @PostMapping
    public ResponseEntity<News> create(@Valid @RequestBody NewsRequest request) {
        return ResponseEntity.ok(newsService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<News> update(@PathVariable Long id, @Valid @RequestBody NewsRequest request) {
        return ResponseEntity.ok(newsService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        newsService.delete(id);
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }
}
