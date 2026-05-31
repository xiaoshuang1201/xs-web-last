package com.xdinglu.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

@TableName("inquiries")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inquiry {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("product_model")
    private String productModel;

    private String name;

    private String phone;

    private String company;

    private String description;

    @Builder.Default
    private String status = "pending";

    @TableField("email_sent")
    @Builder.Default
    private Boolean emailSent = false;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
