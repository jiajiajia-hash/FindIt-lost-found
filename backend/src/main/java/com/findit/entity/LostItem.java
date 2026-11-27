package com.findit.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("lost_item")
public class LostItem extends BaseEntity {
    private Long userId;
    private Long categoryId;
    private String name;
    private String color;
    private LocalDateTime lostTime;
    private String lostLocation;
    private String description;
    private String features;
    private String contact;
    private String status;

    @TableLogic
    private Integer deleted;
}
