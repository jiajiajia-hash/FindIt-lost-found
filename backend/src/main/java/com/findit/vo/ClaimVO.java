package com.findit.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ClaimVO {
    private Long id;
    private Long foundItemId;
    private Long lostItemId;
    private String statement;
    private String proof;
    private String status;
    private String reviewNote;
    private LocalDateTime reviewedAt;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private UserBriefVO claimant;
    private UserBriefVO owner;
    private ItemBriefVO foundItem;
    private ItemBriefVO lostItem;
}
