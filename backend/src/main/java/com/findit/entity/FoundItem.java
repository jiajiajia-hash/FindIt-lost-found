package com.findit.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("found_item")
public class FoundItem extends BaseEntity {
    private Long userId;
    private Long categoryId;
    private String name;
    private String color;
    private LocalDateTime foundTime;
    private String foundLocation;
    private String publicDescription;
    private String publicFeatures;
    private String privateFeatures;
    private String contact;
    private String status;

    @TableLogic
    private Integer deleted;
}
