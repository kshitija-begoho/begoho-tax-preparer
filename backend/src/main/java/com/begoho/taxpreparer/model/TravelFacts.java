package com.begoho.taxpreparer.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.time.LocalDate;

public class TravelFacts {
    private LocalDate arrivalDate;
    private LocalDate lastUsDate = LocalDate.of(2023, 12, 31);

    @Min(0)
    @Max(365)
    private int daysOutsideAfterArrival;

    @Min(0)
    @Max(365)
    private int days2022;

    @Min(0)
    @Max(365)
    private int days2021;

    private String statusNotes = "";

    public LocalDate getArrivalDate() {
        return arrivalDate;
    }

    public void setArrivalDate(LocalDate arrivalDate) {
        this.arrivalDate = arrivalDate;
    }

    public LocalDate getLastUsDate() {
        return lastUsDate;
    }

    public void setLastUsDate(LocalDate lastUsDate) {
        this.lastUsDate = lastUsDate;
    }

    public int getDaysOutsideAfterArrival() {
        return daysOutsideAfterArrival;
    }

    public void setDaysOutsideAfterArrival(int daysOutsideAfterArrival) {
        this.daysOutsideAfterArrival = daysOutsideAfterArrival;
    }

    public int getDays2022() {
        return days2022;
    }

    public void setDays2022(int days2022) {
        this.days2022 = days2022;
    }

    public int getDays2021() {
        return days2021;
    }

    public void setDays2021(int days2021) {
        this.days2021 = days2021;
    }

    public String getStatusNotes() {
        return statusNotes;
    }

    public void setStatusNotes(String statusNotes) {
        this.statusNotes = statusNotes == null ? "" : statusNotes;
    }
}
