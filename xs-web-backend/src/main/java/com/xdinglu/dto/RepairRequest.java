package com.xdinglu.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
public class RepairRequest {

    @NotBlank(message = "请输入姓名")
    @Size(min = 2, max = 20, message = "姓名2-20个字符")
    private String name;

    @NotBlank(message = "请输入手机号码")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入正确的手机号码")
    private String phone;

    @NotBlank(message = "请选择设备型号")
    private String deviceModel;

    @PastOrPresent(message = "购买日期不能是未来日期")
    private LocalDate purchaseDate;

    @NotBlank(message = "请输入故障描述")
    @Size(min = 20, max = 500, message = "故障描述20-500个字符")
    private String description;
}
