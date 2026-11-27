package com.findit.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("match_record")
public class MatchRecord extends BaseEntity {
    private Long lostItemId;
    private Long foundItemId;
    private Double nameScore;
    private Double locationScore;
    private Double timeScore;
    private Double colorScore;
    private Double featureScore;
    private Double totalScore;
    private String level;
    private String reasons;
}
