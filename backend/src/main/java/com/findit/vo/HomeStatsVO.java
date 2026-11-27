package com.findit.vo;

import lombok.Data;

@Data
public class HomeStatsVO {
    private long totalUsers;
    private long totalLost;
    private long totalFound;
    private long returnedItems;
    private long activeMatches;
    private long pendingClaims;
}
