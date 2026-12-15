package fr.avenirsesr.portfolio.statistics.indicator.domain.service;

import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.ACTIVITY_PUBLISHED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.ASSESSMENT_SUBMITTED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.FEEDBACK_REQUESTED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.FEEDBACK_SUBMITTED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.SKILL_ADDED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.TRACE_CREATED;

import fr.avenirsesr.portfolio.common.error.domain.exception.FieldValidationException;
import fr.avenirsesr.portfolio.common.error.domain.model.enums.EErrorCode;
import fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.ActiveUsersIndicator;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.CohortActivity;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.EngagementIndicator;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.GroupCount;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.IndicatorFilter;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.LoginIndicator;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.PeriodCount;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.RetentionCohort;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.UsageIndicator;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EGranularity;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EGroupBy;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EMetric;
import fr.avenirsesr.portfolio.statistics.indicator.domain.port.input.IndicatorService;
import fr.avenirsesr.portfolio.statistics.indicator.domain.port.output.ActivatedAccountProvider;
import fr.avenirsesr.portfolio.statistics.indicator.domain.port.output.repository.IndicatorRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Function;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class IndicatorServiceImpl implements IndicatorService {

  public static final int MAX_RETENTION_PERIODS = 24;

  private final IndicatorRepository indicatorRepository;
  private final ActivatedAccountProvider activatedAccountProvider;
  private final Clock clock;

  @Override
  public ActiveUsersIndicator activeUsers(IndicatorFilter filter) {
    long activeUsers = indicatorRepository.measure(filter, EMetric.ACTIVE_USERS.getMeasure());
    Optional<Long> activatedAccounts = activatedAccountProvider.countActivatedAccounts(filter);

    return new ActiveUsersIndicator(
        activeUsers,
        activatedAccounts.orElse(null),
        rateOfActivated(activeUsers, activatedAccounts));
  }

  @Override
  public LoginIndicator logins(IndicatorFilter filter) {
    long logins = indicatorRepository.measure(filter, EMetric.LOGINS.getMeasure());
    long loggedInUsers = indicatorRepository.measure(filter, EMetric.LOGGED_IN_USERS.getMeasure());
    Optional<Long> activatedAccounts = activatedAccountProvider.countActivatedAccounts(filter);

    return new LoginIndicator(
        logins,
        loggedInUsers,
        rateOfActivated(loggedInUsers, activatedAccounts),
        rate(logins, loggedInUsers));
  }

  @Override
  public EngagementIndicator engagement(IndicatorFilter filter) {
    long activeUsers = indicatorRepository.measure(filter, EMetric.ACTIVE_USERS.getMeasure());
    long engagedUsers = indicatorRepository.measure(filter, EMetric.ENGAGED_USERS.getMeasure());

    return new EngagementIndicator(activeUsers, engagedUsers, rate(engagedUsers, activeUsers));
  }

  @Override
  public UsageIndicator usage(IndicatorFilter filter) {
    Map<EStatisticEventType, Long> counts =
        indicatorRepository.countByEventType(
            filter, EMetric.ENGAGED_USERS.getMeasure().eventTypes());
    Function<EStatisticEventType, Long> count = type -> counts.getOrDefault(type, 0L);

    return new UsageIndicator(
        count.apply(ACTIVITY_PUBLISHED),
        count.apply(SKILL_ADDED),
        count.apply(TRACE_CREATED),
        count.apply(FEEDBACK_REQUESTED),
        count.apply(FEEDBACK_SUBMITTED),
        rate(count.apply(FEEDBACK_SUBMITTED), count.apply(FEEDBACK_REQUESTED)),
        count.apply(ASSESSMENT_SUBMITTED));
  }

  @Override
  public List<GroupCount> breakdown(IndicatorFilter filter, EMetric metric, EGroupBy groupBy) {
    return indicatorRepository.measureByGroup(filter, metric.getMeasure(), groupBy);
  }

  @Override
  public List<PeriodCount> series(
      IndicatorFilter filter, EMetric metric, EGranularity granularity) {
    List<PeriodCount> counts =
        indicatorRepository.measureByPeriod(filter, metric.getMeasure(), granularity);
    if (filter.from() == null || filter.to() == null) {
      return counts;
    }

    Map<LocalDate, Long> countByPeriodStart = new TreeMap<>();
    counts.forEach(count -> countByPeriodStart.put(count.periodStart(), count.count()));
    LocalDate end = filter.to().isAfter(today()) ? today() : filter.to();
    List<PeriodCount> series = new ArrayList<>();
    for (LocalDate periodStart = granularity.truncate(filter.from());
        !periodStart.isAfter(end);
        periodStart = granularity.next(periodStart)) {
      series.add(new PeriodCount(periodStart, countByPeriodStart.getOrDefault(periodStart, 0L)));
    }
    return series;
  }

  @Override
  public List<RetentionCohort> retention(
      IndicatorFilter filter, EGranularity granularity, int periods) {
    if (periods < 1 || periods > MAX_RETENTION_PERIODS) {
      throw new FieldValidationException(EErrorCode.OUT_OF_RANGE, "periods");
    }

    Map<LocalDate, long[]> activeActorsByCohort = new TreeMap<>();
    for (CohortActivity activity : indicatorRepository.findCohortActivities(filter, granularity)) {
      long offset = granularity.between(activity.cohortStart(), activity.periodStart());
      if (offset <= periods) {
        activeActorsByCohort
                .computeIfAbsent(activity.cohortStart(), cohort -> new long[periods + 1])[
                (int) offset] =
            activity.activeActors();
      }
    }

    LocalDate currentPeriodStart = granularity.truncate(today());
    return activeActorsByCohort.entrySet().stream()
        .map(
            entry ->
                RetentionCohort.of(
                    entry.getKey(),
                    entry.getValue(),
                    (int) granularity.between(entry.getKey(), currentPeriodStart)))
        .toList();
  }

  private LocalDate today() {
    return LocalDate.now(clock);
  }

  private static Double rateOfActivated(long count, Optional<Long> activatedAccounts) {
    return activatedAccounts
        .filter(activated -> activated > 0)
        .map(activated -> rate(count, activated))
        .orElse(null);
  }

  private static double rate(long count, long total) {
    return total == 0 ? 0 : (double) count / total;
  }
}
