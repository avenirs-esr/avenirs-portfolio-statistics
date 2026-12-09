package fr.avenirsesr.portfolio.statistics.indicator.domain.model;

import java.time.LocalDate;
import java.util.List;

public record RetentionCohort(LocalDate cohort, long actors, List<RetentionPeriod> periods) {

  public record RetentionPeriod(int offset, long activeActors, double retentionRate) {}
}
