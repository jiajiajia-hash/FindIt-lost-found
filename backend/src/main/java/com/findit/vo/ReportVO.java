package com.findit.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReportVO {
    private Long id;
    private String itemType;
    private Long itemId;
    private String itemTitle;
    private String reason;
    private String description;
    private String status;
    private String handleNote;
    private LocalDateTime handledAt;
    private LocalDateTime createdAt;
    private UserBriefVO reporter;
    private String handledByName;
}
