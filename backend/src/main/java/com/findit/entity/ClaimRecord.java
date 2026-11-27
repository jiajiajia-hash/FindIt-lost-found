package com.findit.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("claim_record")
public class ClaimRecord extends BaseEntity {
    private Long foundItemId;
    private Long lostItemId;
    private Long claimantId;
    private Long ownerId;
    private String statement;
    private String proof;
    private String status;
    private String reviewNote;
    private LocalDateTime reviewedAt;
    private LocalDateTime completedAt;
}
