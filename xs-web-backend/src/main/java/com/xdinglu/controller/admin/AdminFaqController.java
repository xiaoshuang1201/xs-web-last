package com.xdinglu.controller.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdinglu.rag.FaqEntry;
import com.xdinglu.rag.FaqLoader;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/faq")
@RequiredArgsConstructor
public class AdminFaqController {

    private final FaqLoader faqLoader;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @GetMapping
    public ResponseEntity<List<FaqEntry>> list() {
        return ResponseEntity.ok(faqLoader.getEntries());
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> add(@RequestBody FaqEntry entry) throws Exception {
        List<FaqEntry> entries = faqLoader.getEntries();
        entry.setId(entries.stream().mapToInt(FaqEntry::getId).max().orElse(0) + 1);
        entries.add(entry);
        saveToFile(entries);
        return ResponseEntity.ok(Map.of("message", "添加成功"));
    }

    @PutMapping("/{index}")
    public ResponseEntity<Map<String, String>> update(@PathVariable int index,
                                                       @RequestBody FaqEntry entry) throws Exception {
        List<FaqEntry> entries = faqLoader.getEntries();
        if (index < 0 || index >= entries.size()) {
            return ResponseEntity.badRequest().body(Map.of("message", "索引无效"));
        }
        entry.setId(entries.get(index).getId());
        entries.set(index, entry);
        saveToFile(entries);
        return ResponseEntity.ok(Map.of("message", "更新成功"));
    }

    @DeleteMapping("/{index}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable int index) throws Exception {
        List<FaqEntry> entries = faqLoader.getEntries();
        if (index < 0 || index >= entries.size()) {
            return ResponseEntity.badRequest().body(Map.of("message", "索引无效"));
        }
        entries.remove(index);
        saveToFile(entries);
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }

    private void saveToFile(List<FaqEntry> entries) throws Exception {
        File file = new File("src/main/resources/faq-data.json");
        if (!file.exists()) {
            file = new File("E:/xs-web-last/xs-web-backend/src/main/resources/faq-data.json");
        }
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, entries);
        faqLoader.getEntries().clear();
        faqLoader.getEntries().addAll(entries);
    }
}
