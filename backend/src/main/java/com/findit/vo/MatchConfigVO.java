package com.findit.vo;

import lombok.Data;

@Data
public class MatchConfigVO {
    private double nameWeight;
    private double locationWeight;
    private double timeWeight;
    private double colorWeight;
    private double featureWeight;
    private int highThreshold;
    private int mediumThreshold;
    private int possibleThreshold;
    private String formula;
}
