package com.findit.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class AdminDashboardVO {
    private Totals totals = new Totals();
    private List<TrendPoint> trend = new ArrayList<>();
    private List<CategoryStat> categoryStats = new ArrayList<>();

    @Data
    public static class Totals {
        private long userCount;
        private long lostCount;
        private long foundCount;
        private long returnedCount;
        private long pendingClaimCount;
        private long activeMatchCount;
    }

    @Data
    public static class TrendPoint {
        private String date;
        private long lostCount;
        private long foundCount;
    }

    @Data
    public static class CategoryStat {
        private String name;
        private long lostCount;
        private long foundCount;
    }
}
