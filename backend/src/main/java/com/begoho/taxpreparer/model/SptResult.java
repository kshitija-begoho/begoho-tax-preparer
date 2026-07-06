package com.begoho.taxpreparer.model;

public record SptResult(
        int days2023,
        int days2022,
        int days2021,
        double weightedTotal,
        boolean meets31DayRule,
        boolean meets183DayRule,
        boolean meetsSubstantialPresence,
        String summary
) {
}
