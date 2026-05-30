package com.xdinglu.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.xdinglu.dto.ChatRequest;
import com.xdinglu.dto.ChatResponse;
import com.xdinglu.entity.Product;
import com.xdinglu.rag.FaqEntry;
import com.xdinglu.rag.FaqLoader;
import com.xdinglu.rag.SimpleVectorMatcher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final FaqLoader faqLoader;
    private final SimpleVectorMatcher matcher;
    private final ProductService productService;
    private final RestTemplate deepseekRestTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final AdminConfigService configService;

    @Value("${deepseek.api-url}")
    private String apiUrl;

    @Value("${deepseek.model}")
    private String model;

    @Value("${app.company-name}")
    private String companyName;

    public ChatResponse chat(ChatRequest request) {
        // 1. RAG match
        Optional<FaqEntry> match = matcher.match(request.getMessage(), faqLoader.getEntries());
        if (match.isPresent()) {
            FaqEntry entry = match.get();
            return ChatResponse.builder()
                    .reply(entry.getAnswer())
                    .source("faq")
                    .suggestions(List.of("还有其他问题吗？", "需要询价？", "我要报修"))
                    .build();
        }

        // 2. DeepSeek fallback
        try {
            String reply = callDeepSeek(request);
            return ChatResponse.builder()
                    .reply(reply)
                    .source("deepseek")
                    .suggestions(List.of("还有其他问题吗？", "需要询价？"))
                    .build();
        } catch (Exception e) {
            log.error("DeepSeek API 调用异常", e);
            return fallback();
        }
    }

    private String callDeepSeek(ChatRequest request) throws Exception {
        ObjectNode body = objectMapper.createObjectNode();
        body.put("model", model);

        ArrayNode messages = body.putArray("messages");

        ObjectNode sysMsg = objectMapper.createObjectNode();
        sysMsg.put("role", "system");
        sysMsg.put("content", buildSystemPrompt());
        messages.add(sysMsg);

        if (request.getHistory() != null) {
            for (ChatRequest.ChatMessage msg : request.getHistory()) {
                ObjectNode m = objectMapper.createObjectNode();
                m.put("role", msg.getRole());
                m.put("content", msg.getContent());
                messages.add(m);
            }
        }

        ObjectNode userMsg = objectMapper.createObjectNode();
        userMsg.put("role", "user");
        userMsg.put("content", request.getMessage());
        messages.add(userMsg);

        body.put("temperature", 0.7);
        body.put("max_tokens", 800);

        String response = deepseekRestTemplate.postForObject(apiUrl, body.toString(), String.class);
        JsonNode root = objectMapper.readTree(response);
        return root.path("choices").get(0).path("message").path("content").asText();
    }

    private String buildSystemPrompt() {
        String customPrompt = configService.get("system_prompt", "");
        if (customPrompt != null && !customPrompt.isBlank()) {
            return customPrompt;
        }

        List<Product> products = productService.findAll(null);
        StringBuilder productInfo = new StringBuilder();
        for (Product p : products) {
            productInfo.append(String.format("- %s (%s): %s, 功率%s\n", p.getName(), p.getModel(), p.getDescription(), p.getPowerRange()));
        }

        return String.format("""
                你是%s的智能客服助手。请根据以下产品信息回答用户问题：

                产品列表：
                %s

                规则：
                1. 只回答电炉产品、选型、售后相关的问题
                2. 遇到询价需求，引导用户填写在线询价表单
                3. 遇到报修需求，引导用户填写售后报修表单
                4. 回答简洁专业，不超过300字
                5. 无法回答时，建议用户拨打公司电话
                """, companyName, productInfo.toString());
    }

    private ChatResponse fallback() {
        return ChatResponse.builder()
                .reply("抱歉，服务暂时繁忙，请稍后重试。您也可以直接拨打我们的咨询电话，我们会尽快为您服务。")
                .source("fallback")
                .suggestions(List.of("在线询价", "售后报修", "产品中心"))
                .build();
    }
}
