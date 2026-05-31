package com.xdinglu.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

@TableName("products")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String model;

    private String name;

    private String category;

    @TableField("power_range")
    private String powerRange;

    @TableField("frequency_range")
    private String frequencyRange;

    private String voltage;

    private String description;

    private String features;

    private String specs;

    @TableField("image_url")
    private String imageUrl;

    @TableField("sort_order")
    private Integer sortOrder;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
