package fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;

public enum EGranularity {
  DAY(ChronoUnit.DAYS),
  WEEK(ChronoUnit.WEEKS),
  MONTH(ChronoUnit.MONTHS);

  private final ChronoUnit unit;

  EGranularity(ChronoUnit unit) {
    this.unit = unit;
  }

  public LocalDate truncate(LocalDate date) {
    return switch (this) {
      case DAY -> date;
      case WEEK -> date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
      case MONTH -> date.withDayOfMonth(1);
    };
  }

  public LocalDate next(LocalDate period) {
    return period.plus(1, unit);
  }

  public long between(LocalDate from, LocalDate to) {
    return unit.between(from, to);
  }
}
