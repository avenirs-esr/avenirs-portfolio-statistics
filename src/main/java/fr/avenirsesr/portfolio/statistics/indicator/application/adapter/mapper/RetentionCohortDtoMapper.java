package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.mapper;

import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto.RetentionCohortDTO;
import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto.RetentionPeriodDTO;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.RetentionCohort;

public class RetentionCohortDtoMapper {

  public static final RetentionCohortDtoMapper INSTANCE = new RetentionCohortDtoMapper();

  private RetentionCohortDtoMapper() {}

  public RetentionCohortDTO toDTO(RetentionCohort retentionCohort) {
    return new RetentionCohortDTO(
        retentionCohort.cohortStart(),
        retentionCohort.cohortSize(),
        retentionCohort.retentionPeriods().stream()
            .map(
                period ->
                    new RetentionPeriodDTO(
                        period.offset(), period.activeActors(), period.retentionRate()))
            .toList());
  }
}
