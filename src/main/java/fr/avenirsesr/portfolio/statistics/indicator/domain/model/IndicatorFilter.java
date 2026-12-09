package fr.avenirsesr.portfolio.statistics.indicator.domain.model;

import fr.avenirsesr.portfolio.common.data.domain.model.enums.EUserCategory;
import java.time.LocalDate;
import java.util.UUID;

public record IndicatorFilter(
    LocalDate from, LocalDate to, UUID institutionId, UUID programId, EUserCategory actorCategory) {

  public IndicatorFilter withoutPeriod() {
    return new IndicatorFilter(null, null, institutionId, programId, actorCategory);
  }

  public IndicatorFilter periodOnly() {
    return new IndicatorFilter(from, to, null, null, null);
  }
}
