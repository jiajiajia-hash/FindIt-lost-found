package com.findit.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class MatchVO {
    private Long id;
    private Double nameScore;
    private Double locationScore;
    private Double timeScore;
    private Double colorScore;
    private Double featureScore;
    private Double totalScore;
    private String level;
    private String levelLabel;
    private List<String> reasons = new ArrayList<>();
    private ItemBriefVO lostItem;
    private ItemBriefVO foundItem;
    private LocalDateTime createdAt;
    private Boolean involvesMyLost;
    private Boolean involvesMyFound;
}
