package com.findit.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "findit.match")
public class MatchProperties {
    private double nameWeight = 0.30;
    private double locationWeight = 0.25;
    private double timeWeight = 0.20;
    private double colorWeight = 0.15;
    private double featureWeight = 0.10;
    private int highThreshold = 85;
    private int mediumThreshold = 70;
    private int possibleThreshold = 50;
    private boolean recalculateOnStartup = true;

    public double totalWeight() {
        return nameWeight + locationWeight + timeWeight + colorWeight + featureWeight;
    }
}
