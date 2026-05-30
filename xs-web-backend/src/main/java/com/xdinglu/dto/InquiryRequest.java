package com.xdinglu.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class InquiryRequest {

    private String productModel;

    @NotBlank(message = "请输入姓名")
    @Size(min = 2, max = 20, message = "姓名2-20个字符")
    private String name;

    @NotBlank(message = "请输入手机号码")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入正确的手机号码")
    private String phone;

    @Size(max = 100, message = "公司名称最长100个字符")
    private String company;

    @NotBlank(message = "请输入需求描述")
    @Size(min = 10, max = 500, message = "需求描述10-500个字符")
    private String description;
}
