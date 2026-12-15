package fr.avenirsesr.portfolio.statistics.indicator.domain.model;

import fr.avenirsesr.portfolio.common.data.domain.model.enums.EUserCategory;
import fr.avenirsesr.portfolio.common.error.domain.exception.BusinessException;
import fr.avenirsesr.portfolio.common.error.domain.model.enums.EErrorCode;
import java.time.LocalDate;
import java.util.UUID;

public record IndicatorFilter(
    LocalDate from, LocalDate to, UUID institutionId, UUID programId, EUserCategory actorCategory) {

  public IndicatorFilter {
    if (from != null && to != null && to.isBefore(from)) {
      throw new BusinessException(EErrorCode.END_DATE_BEFORE_START_DATE);
    }
  }
}
