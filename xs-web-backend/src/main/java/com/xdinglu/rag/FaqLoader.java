package com.xdinglu.rag;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class FaqLoader {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Getter
    private List<FaqEntry> entries = new ArrayList<>();

    @PostConstruct
    public void load() {
        try {
            ClassPathResource resource = new ClassPathResource("faq-data.json");
            InputStream is = resource.getInputStream();
            entries = objectMapper.readValue(is, new TypeReference<List<FaqEntry>>() {});
            log.info("FAQ 加载成功，共 {} 条", entries.size());
        } catch (Exception e) {
            log.warn("FAQ 加载失败，将只使用 DeepSeek: {}", e.getMessage());
            entries = new ArrayList<>();
        }
    }
}
