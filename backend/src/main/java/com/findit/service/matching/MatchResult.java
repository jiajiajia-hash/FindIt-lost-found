package com.findit.service.matching;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchResult {
    private double nameScore;
    private double locationScore;
    private double timeScore;
    private double colorScore;
    private double featureScore;
    private double totalScore;
    private String level;
    private List<String> reasons = new ArrayList<>();
}
