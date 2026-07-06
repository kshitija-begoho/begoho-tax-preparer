package com.begoho.taxpreparer.service;

import com.begoho.taxpreparer.model.SptResult;
import com.begoho.taxpreparer.model.TravelFacts;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class SptService {
    public SptResult calculate(TravelFacts facts) {
        if (facts == null || facts.getArrivalDate() == null || facts.getLastUsDate() == null) {
            return new SptResult(0, 0, 0, 0, false, false, false, "Travel dates are required.");
        }

        int gross2023Days = inclusiveDays(facts.getArrivalDate(), facts.getLastUsDate());
        int days2023 = Math.max(0, gross2023Days - clamp(facts.getDaysOutsideAfterArrival(), 0, 365));
        int days2022 = clamp(facts.getDays2022(), 0, 365);
        int days2021 = clamp(facts.getDays2021(), 0, 365);
        double weightedTotal = days2023 + days2022 / 3.0 + days2021 / 6.0;
        boolean meets31DayRule = days2023 >= 31;
        boolean meets183DayRule = weightedTotal >= 183;
        boolean meetsSpt = meets31DayRule && meets183DayRule;
        String summary = meetsSpt
                ? "Substantial presence test is likely met from the entered facts."
                : "Substantial presence test is likely not met from the entered facts.";

        return new SptResult(days2023, days2022, days2021, weightedTotal, meets31DayRule, meets183DayRule, meetsSpt, summary);
    }

    private int inclusiveDays(LocalDate start, LocalDate end) {
        if (end.isBefore(start)) {
            return 0;
        }
        return Math.toIntExact(ChronoUnit.DAYS.between(start, end) + 1);
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
