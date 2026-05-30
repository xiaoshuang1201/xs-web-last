package com.xdinglu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NewsRequest {

    @NotBlank(message = "请输入标题")
    @Size(max = 200, message = "标题最长200个字符")
    private String title;

    @Size(max = 500, message = "摘要最长500个字符")
    private String summary;

    @NotBlank(message = "请输入正文")
    private String content;

    @Size(max = 500, message = "封面图URL最长500个字符")
    private String coverUrl;

    private LocalDateTime publishedAt;
}
