package com.xdinglu.service;

import com.xdinglu.dto.ChatRequest;
import com.xdinglu.dto.ChatResponse;
import com.xdinglu.entity.Product;
import com.xdinglu.rag.FaqEntry;
import com.xdinglu.rag.FaqLoader;
import com.xdinglu.rag.SimpleVectorMatcher;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 智能客服服务
 * 流程：
 *  1) 本地 RAG 高分命中 FAQ -> 直接返回 FAQ 答案
 *  2) 未命中 -> 召回 Top-N 相关 FAQ 作为上下文，调用 LLM 正常问答
 *  3) LLM 调用失败 -> 兜底文案
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    /** RAG 召回作为 LLM 上下文的最大 FAQ 条数 */
    private static final int CONTEXT_TOP_N = 3;

    private final FaqLoader faqLoader;
    private final SimpleVectorMatcher matcher;
    private final ProductService productService;
    private final ChatClient.Builder chatClientBuilder;
    private final AdminConfigService configService;

    @Value("${app.company-name}")
    private String companyName;

    /** classpath:prompts/system-prompt.md，作为默认 prompt 模板 */
    @Value("classpath:prompts/system-prompt.md")
    private Resource systemPromptResource;

    private String defaultPromptTemplate;
    private ChatClient chatClient;

    @PostConstruct
    public void init() {
        try {
            this.defaultPromptTemplate = systemPromptResource.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.error("加载 system-prompt.md 失败，将使用内置兜底模板", e);
            this.defaultPromptTemplate = """
                    你是{companyName}的智能客服助手。

                    产品资料：
                    {productInfo}

                    参考资料：
                    {faqContext}

                    请专业、简洁地回答用户的电炉相关问题，控制在 300 字以内。
                    """;
        }
        this.chatClient = chatClientBuilder.build();
    }

    public ChatResponse chat(ChatRequest request) {
        String userMsg = request.getMessage();

        // 1. RAG 高分直接命中
        Optional<FaqEntry> match = matcher.match(userMsg, faqLoader.getEntries());
        if (match.isPresent()) {
            FaqEntry entry = match.get();
            return ChatResponse.builder()
                    .reply(entry.getAnswer())
                    .source("faq")
                    .suggestions(List.of("还有其他问题吗？", "需要询价？", "我要报修"))
                    .build();
        }

        // 2. 未命中：召回相关 FAQ 作为上下文，调用 LLM
        List<FaqEntry> relatedFaqs = matcher.topRelevant(userMsg, faqLoader.getEntries(), CONTEXT_TOP_N);
        try {
            String reply = callAi(request, relatedFaqs);
            return ChatResponse.builder()
                    .reply(reply)
                    .source(relatedFaqs.isEmpty() ? "llm" : "llm-rag")
                    .suggestions(List.of("还有其他问题吗？", "需要询价？", "我要报修"))
                    .build();
        } catch (Exception e) {
            log.error("Spring AI 调用异常", e);
            return fallback();
        }
    }

    private String callAi(ChatRequest request, List<FaqEntry> relatedFaqs) {
        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(buildSystemPrompt(relatedFaqs)));

        if (request.getHistory() != null) {
            for (ChatRequest.ChatMessage msg : request.getHistory()) {
                if ("assistant".equalsIgnoreCase(msg.getRole())) {
                    messages.add(new AssistantMessage(msg.getContent()));
                } else {
                    messages.add(new UserMessage(msg.getContent()));
                }
            }
        }

        messages.add(new UserMessage(request.getMessage()));

        return chatClient.prompt(new Prompt(messages))
                .call()
                .content();
    }

    /**
     * 构建系统 Prompt：
     *  - 优先使用管理后台配置的自定义 prompt（system_prompt）
     *  - 否则使用 classpath:prompts/system-prompt.md 模板
     *  - 模板支持占位符：{companyName} / {productInfo} / {faqContext}
     */
    private String buildSystemPrompt(List<FaqEntry> relatedFaqs) {
        String template = configService.get("system_prompt", "");
        if (template == null || template.isBlank()) {
            template = defaultPromptTemplate;
        }

        String productInfo = buildProductInfo();
        String faqContext = buildFaqContext(relatedFaqs);

        return template
                .replace("{companyName}", companyName == null ? "" : companyName)
                .replace("{productInfo}", productInfo)
                .replace("{faqContext}", faqContext);
    }

    private String buildProductInfo() {
        List<Product> products = productService.findAll(null);
        if (products == null || products.isEmpty()) {
            return "（暂无产品资料）";
        }
        StringBuilder sb = new StringBuilder();
        for (Product p : products) {
            sb.append(String.format("- %s (%s): %s, 功率%s%n",
                    p.getName(), p.getModel(), p.getDescription(), p.getPowerRange()));
        }
        return sb.toString().trim();
    }

    private String buildFaqContext(List<FaqEntry> relatedFaqs) {
        if (relatedFaqs == null || relatedFaqs.isEmpty()) {
            return "（暂无相关 FAQ）";
        }
        StringBuilder sb = new StringBuilder();
        for (FaqEntry f : relatedFaqs) {
            sb.append("Q: ").append(f.getQuestion()).append('\n')
              .append("A: ").append(f.getAnswer()).append("\n\n");
        }
        return sb.toString().trim();
    }

    private ChatResponse fallback() {
        return ChatResponse.builder()
                .reply("抱歉，服务暂时繁忙，请稍后重试。您也可以直接拨打我们的咨询电话，我们会尽快为您服务。")
                .source("fallback")
                .suggestions(List.of("在线询价", "售后报修", "产品中心"))
                .build();
    }
}
