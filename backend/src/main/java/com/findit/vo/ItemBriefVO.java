package com.findit.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ItemBriefVO {
    private Long id;
    private String type;
    private String name;
    private String coverImage;
    private String status;
    private String color;
    private LocalDateTime eventTime;
    private String location;
    private String categoryName;
    private Long ownerId;
}
