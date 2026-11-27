package com.findit.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class ItemVO {
    private Long id;
    private String type;
    private String name;
    private Long categoryId;
    private String categoryName;
    private String categoryIcon;
    private String categoryColor;
    private String color;
    private LocalDateTime eventTime;
    private String location;
    private String description;
    private String features;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String privateFeatures;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String contact;
    private String status;
    private LocalDateTime createdAt;
    private UserBriefVO publisher;
    private List<ImageVO> images = new ArrayList<>();
    private String coverImage;
    private Boolean favorited = false;
    private Long favoriteId;
    private Boolean owner = false;
    private Boolean editable = false;
}
