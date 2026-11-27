package com.findit.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("item_image")
public class ItemImage extends BaseEntity {
    private String itemType;
    private Long itemId;
    private Long uploaderId;
    private String url;
    private String originalName;
    private Long size;
    private String contentType;
    private Integer sortOrder;
}
