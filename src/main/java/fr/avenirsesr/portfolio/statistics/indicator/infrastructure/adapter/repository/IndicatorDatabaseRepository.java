package fr.avenirsesr.portfolio.statistics.indicator.infrastructure.adapter.repository;

import fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.CohortActivity;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.GroupCount;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.IndicatorFilter;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.IndicatorMeasure;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.PeriodCount;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EGranularity;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EGroupBy;
import fr.avenirsesr.portfolio.statistics.indicator.domain.port.output.repository.IndicatorRepository;
import fr.avenirsesr.portfolio.statistics.indicator.infrastructure.adapter.repository.IndicatorJpaRepository.CountRow;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class IndicatorDatabaseRepository implements IndicatorRepository {

  private final IndicatorJpaRepository jpaRepository;

  @Override
  public long measure(IndicatorFilter filter, IndicatorMeasure measure) {
    var scope = Scope.of(filter, measure.eventTypes());
    return valueOf(
        jpaRepository.measure(
            scope.eventTypes(),
            scope.institutionId(),
            scope.programId(),
            scope.actorCategory(),
            scope.from(),
            scope.to()),
        measure);
  }

  @Override
  public Map<EStatisticEventType, Long> countByEventType(
      IndicatorFilter filter, Set<EStatisticEventType> eventTypes) {
    var scope = Scope.of(filter, eventTypes);
    Map<EStatisticEventType, Long> counts = new EnumMap<>(EStatisticEventType.class);
    jpaRepository
        .countByEventType(
            scope.eventTypes(),
            scope.institutionId(),
            scope.programId(),
            scope.actorCategory(),
            scope.from(),
            scope.to())
        .forEach(row -> counts.put(EStatisticEventType.valueOf(row.getLabel()), row.getEvents()));
    return counts;
  }

  @Override
  public List<GroupCount> measureByGroup(
      IndicatorFilter filter, IndicatorMeasure measure, EGroupBy groupBy) {
    var scope = Scope.of(filter, measure.eventTypes());
    return jpaRepository
        .measureByGroup(
            groupKeyOf(groupBy),
            scope.eventTypes(),
            scope.institutionId(),
            scope.programId(),
            scope.actorCategory(),
            scope.from(),
            scope.to())
        .stream()
        .map(row -> new GroupCount(row.getLabel(), valueOf(row, measure)))
        .toList();
  }

  @Override
  public List<PeriodCount> measureByPeriod(
      IndicatorFilter filter, IndicatorMeasure measure, EGranularity granularity) {
    var scope = Scope.of(filter, measure.eventTypes());
    return jpaRepository
        .measureByPeriod(
            unitOf(granularity),
            scope.eventTypes(),
            scope.institutionId(),
            scope.programId(),
            scope.actorCategory(),
            scope.from(),
            scope.to())
        .stream()
        .map(row -> new PeriodCount(row.getPeriod(), valueOf(row, measure)))
        .toList();
  }

  @Override
  public List<CohortActivity> findCohortActivities(
      IndicatorFilter filter, EGranularity granularity) {
    var scope = Scope.of(filter, Set.of());
    return jpaRepository
        .findCohortActivities(
            unitOf(granularity),
            scope.eventTypes(),
            scope.institutionId(),
            scope.programId(),
            scope.actorCategory(),
            scope.from(),
            scope.to())
        .stream()
        .map(row -> new CohortActivity(row.getCohort(), row.getPeriod(), row.getActors()))
        .toList();
  }

  private static long valueOf(CountRow row, IndicatorMeasure measure) {
    return measure.distinctActors() ? row.getActors() : row.getEvents();
  }

  private static String groupKeyOf(EGroupBy groupBy) {
    return switch (groupBy) {
      case ACTOR_CATEGORY -> "ACTOR_CATEGORY";
      case INSTITUTION -> "INSTITUTION";
      case PROGRAM -> "PROGRAM";
    };
  }

  // Unit of the PostgreSQL date_trunc function
  private static String unitOf(EGranularity granularity) {
    return switch (granularity) {
      case DAY -> "day";
      case WEEK -> "week";
      case MONTH -> "month";
    };
  }

  private record Scope(
      Collection<String> eventTypes,
      String institutionId,
      String programId,
      String actorCategory,
      Instant from,
      Instant to) {

    static Scope of(IndicatorFilter filter, Set<EStatisticEventType> eventTypes) {
      var types = eventTypes.isEmpty() ? Arrays.asList(EStatisticEventType.values()) : eventTypes;
      return new Scope(
          types.stream().map(Enum::name).toList(),
          Objects.toString(filter.institutionId(), null),
          Objects.toString(filter.programId(), null),
          Objects.toString(filter.actorCategory(), null),
          startOf(filter.from()),
          filter.to() == null ? null : startOf(filter.to().plusDays(1)));
    }

    private static Instant startOf(LocalDate date) {
      return date == null ? null : date.atStartOfDay(ZoneOffset.UTC).toInstant();
    }
  }
}
