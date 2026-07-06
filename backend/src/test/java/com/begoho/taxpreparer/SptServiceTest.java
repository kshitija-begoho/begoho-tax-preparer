package com.begoho.taxpreparer;

import com.begoho.taxpreparer.model.SptResult;
import com.begoho.taxpreparer.model.TravelFacts;
import com.begoho.taxpreparer.service.SptService;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class SptServiceTest {
    private final SptService service = new SptService();

    @Test
    void calculatesWeightedSubstantialPresenceDays() {
        TravelFacts facts = new TravelFacts();
        facts.setArrivalDate(LocalDate.of(2023, 7, 1));
        facts.setLastUsDate(LocalDate.of(2023, 12, 31));
        facts.setDaysOutsideAfterArrival(0);
        facts.setDays2022(0);
        facts.setDays2021(0);

        SptResult result = service.calculate(facts);

        assertThat(result.days2023()).isEqualTo(184);
        assertThat(result.weightedTotal()).isEqualTo(184.0);
        assertThat(result.meets31DayRule()).isTrue();
        assertThat(result.meets183DayRule()).isTrue();
        assertThat(result.meetsSubstantialPresence()).isTrue();
    }

    @Test
    void requiresBothThirtyOneCurrentYearDaysAndWeightedOneEightyThreeDays() {
        TravelFacts facts = new TravelFacts();
        facts.setArrivalDate(LocalDate.of(2023, 12, 15));
        facts.setLastUsDate(LocalDate.of(2023, 12, 31));
        facts.setDays2022(365);
        facts.setDays2021(365);

        SptResult result = service.calculate(facts);

        assertThat(result.days2023()).isEqualTo(17);
        assertThat(result.weightedTotal()).isGreaterThan(183.0);
        assertThat(result.meets31DayRule()).isFalse();
        assertThat(result.meetsSubstantialPresence()).isFalse();
    }
}
