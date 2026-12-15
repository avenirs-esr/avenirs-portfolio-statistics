package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.mapper;

import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto.PeriodCountDTO;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.PeriodCount;

public class PeriodCountDtoMapper {

  public static final PeriodCountDtoMapper INSTANCE = new PeriodCountDtoMapper();

  private PeriodCountDtoMapper() {}

  public PeriodCountDTO toDTO(PeriodCount periodCount) {
    return new PeriodCountDTO(periodCount.periodStart(), periodCount.count());
  }
}
