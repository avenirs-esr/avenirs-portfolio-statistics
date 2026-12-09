package fr.avenirsesr.portfolio.statistics.indicator.domain.model;

import java.time.LocalDate;

public record CohortActivity(LocalDate cohort, LocalDate period, long actors) {}
