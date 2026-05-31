package com.xdinglu.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@TableName("repairs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Repair {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String name;

    private String phone;

    @TableField("device_model")
    private String deviceModel;

    @TableField("purchase_date")
    private LocalDate purchaseDate;

    private String description;

    @Builder.Default
    private String status = "pending";

    @TableField("email_sent")
    @Builder.Default
    private Boolean emailSent = false;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
