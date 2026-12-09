package fr.avenirsesr.portfolio.statistics.indicator.domain.model;

import java.time.LocalDate;

public record PeriodCount(LocalDate period, long value) {}
