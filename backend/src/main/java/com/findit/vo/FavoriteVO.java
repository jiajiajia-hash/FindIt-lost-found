package com.findit.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FavoriteVO {
    private Long id;
    private String itemType;
    private Long itemId;
    private LocalDateTime createdAt;
    private ItemBriefVO item;
}
