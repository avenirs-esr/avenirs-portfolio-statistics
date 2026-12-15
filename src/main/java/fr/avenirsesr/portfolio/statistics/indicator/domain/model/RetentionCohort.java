package fr.avenirsesr.portfolio.statistics.indicator.domain.model;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;

public record RetentionCohort(
    LocalDate cohortStart, long cohortSize, List<RetentionPeriod> retentionPeriods) {

  public static RetentionCohort of(
      LocalDate cohortStart, long[] activeActorsByOffset, int elapsedPeriods) {
    long cohortSize = activeActorsByOffset[0];
    List<RetentionPeriod> retentionPeriods =
        IntStream.rangeClosed(1, Math.min(elapsedPeriods, activeActorsByOffset.length - 1))
            .mapToObj(
                offset ->
                    new RetentionPeriod(
                        offset,
                        activeActorsByOffset[offset],
                        cohortSize == 0 ? 0 : (double) activeActorsByOffset[offset] / cohortSize))
            .toList();
    return new RetentionCohort(cohortStart, cohortSize, retentionPeriods);
  }

  public record RetentionPeriod(int offset, long activeActors, double retentionRate) {}
}
