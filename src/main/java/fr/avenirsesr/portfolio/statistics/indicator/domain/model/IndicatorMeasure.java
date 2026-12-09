package fr.avenirsesr.portfolio.statistics.indicator.domain.model;

import fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType;
import java.util.Set;

public record IndicatorMeasure(Set<EStatisticEventType> eventTypes, boolean distinctActors) {

  public static IndicatorMeasure events(Set<EStatisticEventType> eventTypes) {
    return new IndicatorMeasure(Set.copyOf(eventTypes), false);
  }

  public static IndicatorMeasure actors(Set<EStatisticEventType> eventTypes) {
    return new IndicatorMeasure(Set.copyOf(eventTypes), true);
  }
}
