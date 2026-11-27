package com.findit.vo;

import lombok.Data;

@Data
public class UserStatsVO {
    private long lostCount;
    private long foundCount;
    private long favoriteCount;
    private long claimCount;
    private long receivedPendingCount;
    private long unreadCount;
}
