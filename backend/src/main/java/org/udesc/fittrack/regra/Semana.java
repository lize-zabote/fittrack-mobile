package org.udesc.fittrack.regra;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

public record Semana(LocalDate inicio, LocalDate fim) {

    public static Semana de(LocalDate dia) {
        LocalDate segunda = dia.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return new Semana(segunda, segunda.plusDays(6));
    }
}
