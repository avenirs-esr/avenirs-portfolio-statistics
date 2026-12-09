package fr.avenirsesr.portfolio.statistics.indicator.domain.service;

import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.ACTIVITY_PUBLISHED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.ASSESSMENT_SUBMITTED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.FEEDBACK_REQUESTED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.FEEDBACK_SUBMITTED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.SKILL_ADDED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.TRACE_CREATED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.USER_LOGGED_IN;

import fr.avenirsesr.portfolio.common.error.domain.exception.BusinessException;
import fr.avenirsesr.portfolio.common.error.domain.exception.FieldValidationException;
import fr.avenirsesr.portfolio.common.error.domain.model.enums.EErrorCode;
import fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.ActiveUsersIndicator;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.CohortActivity;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.EngagementIndicator;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.GroupCount;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.IndicatorFilter;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.IndicatorMeasure;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.LoginIndicator;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.PeriodCount;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.RetentionCohort;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.RetentionCohort.RetentionPeriod;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.UsageIndicator;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EGranularity;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EGroupBy;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EIndicator;
import fr.avenirsesr.portfolio.statistics.indicator.domain.port.input.IndicatorService;
import fr.avenirsesr.portfolio.statistics.indicator.domain.port.output.ActivatedAccountProvider;
import fr.avenirsesr.portfolio.statistics.indicator.domain.port.output.repository.IndicatorRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.IntStream;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class IndicatorServiceImpl implements IndicatorService {

  public static final int MAX_RETENTION_PERIODS = 24;

  public static final Set<EStatisticEventType> ENGAGEMENT_EVENT_TYPES =
      Set.of(
          ACTIVITY_PUBLISHED,
          SKILL_ADDED,
          TRACE_CREATED,
          FEEDBACK_REQUESTED,
          FEEDBACK_SUBMITTED,
          ASSESSMENT_SUBMITTED);

  private final IndicatorRepository indicatorRepository;
  private final ActivatedAccountProvider activatedAccountProvider;

  @Override
  public ActiveUsersIndicator activeUsers(IndicatorFilter filter) {
    validate(filter);
    long activeUsers = indicatorRepository.count(filter, measureOf(EIndicator.ACTIVE_USERS));
    Optional<Long> activatedAccounts = activatedAccountProvider.countActivatedAccounts(filter);

    return new ActiveUsersIndicator(
        activeUsers,
        activatedAccounts.orElse(null),
        rateOfActivated(activeUsers, activatedAccounts));
  }

  @Override
  public LoginIndicator logins(IndicatorFilter filter) {
    validate(filter);
    long logins = indicatorRepository.count(filter, measureOf(EIndicator.LOGINS));
    long distinctUsers =
        indicatorRepository.count(filter, IndicatorMeasure.actors(Set.of(USER_LOGGED_IN)));
    Optional<Long> activatedAccounts = activatedAccountProvider.countActivatedAccounts(filter);

    return new LoginIndicator(
        logins,
        distinctUsers,
        rateOfActivated(distinctUsers, activatedAccounts),
        rate(logins, distinctUsers));
  }

  @Override
  public EngagementIndicator engagement(IndicatorFilter filter) {
    validate(filter);
    long activeUsers = indicatorRepository.count(filter, measureOf(EIndicator.ACTIVE_USERS));
    long engagedUsers = indicatorRepository.count(filter, measureOf(EIndicator.ENGAGED_USERS));

    return new EngagementIndicator(activeUsers, engagedUsers, rate(engagedUsers, activeUsers));
  }

  @Override
  public List<RetentionCohort> retention(
      IndicatorFilter filter, EGranularity granularity, int periods) {
    validate(filter);
    if (periods < 1) {
      throw new FieldValidationException(EErrorCode.NOT_NULL, "periods");
    }
    if (periods > MAX_RETENTION_PERIODS) {
      throw new FieldValidationException(EErrorCode.TOO_LONG, "periods");
    }

    Map<LocalDate, long[]> activeActorsByCohort = new TreeMap<>();
    for (CohortActivity activity : indicatorRepository.cohortActivity(filter, granularity)) {
      long offset = granularity.between(activity.cohort(), activity.period());
      if (offset <= periods) {
        activeActorsByCohort
                .computeIfAbsent(activity.cohort(), cohort -> new long[periods + 1])[(int) offset] =
            activity.actors();
      }
    }

    return activeActorsByCohort.entrySet().stream()
        .map(entry -> cohort(entry.getKey(), entry.getValue()))
        .toList();
  }

  @Override
  public UsageIndicator usages(IndicatorFilter filter) {
    validate(filter);
    Map<EStatisticEventType, Long> counts =
        indicatorRepository.countByEventType(filter, ENGAGEMENT_EVENT_TYPES);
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
  public List<GroupCount> breakdown(
      IndicatorFilter filter, EIndicator indicator, EGroupBy groupBy) {
    validate(filter);
    return indicatorRepository.countByGroup(filter, measureOf(indicator), groupBy);
  }

  @Override
  public List<PeriodCount> series(
      IndicatorFilter filter, EIndicator indicator, EGranularity granularity) {
    validate(filter);
    List<PeriodCount> counts =
        indicatorRepository.countByPeriod(filter, measureOf(indicator), granularity);
    if (filter.from() == null || filter.to() == null) {
      return counts;
    }

    Map<LocalDate, Long> valueByPeriod = new TreeMap<>();
    counts.forEach(count -> valueByPeriod.put(count.period(), count.value()));
    List<PeriodCount> series = new ArrayList<>();
    for (LocalDate period = granularity.truncate(filter.from());
        !period.isAfter(filter.to());
        period = granularity.next(period)) {
      series.add(new PeriodCount(period, valueByPeriod.getOrDefault(period, 0L)));
    }
    return series;
  }

  private IndicatorMeasure measureOf(EIndicator indicator) {
    return switch (indicator) {
      case ACTIVE_USERS -> IndicatorMeasure.actors(Set.of());
      case LOGINS -> IndicatorMeasure.events(Set.of(USER_LOGGED_IN));
      case ENGAGED_USERS -> IndicatorMeasure.actors(ENGAGEMENT_EVENT_TYPES);
      case ACTIVITIES_PUBLISHED -> IndicatorMeasure.events(Set.of(ACTIVITY_PUBLISHED));
      case SKILLS_ADDED -> IndicatorMeasure.events(Set.of(SKILL_ADDED));
      case TRACES_CREATED -> IndicatorMeasure.events(Set.of(TRACE_CREATED));
      case FEEDBACKS_REQUESTED -> IndicatorMeasure.events(Set.of(FEEDBACK_REQUESTED));
      case FEEDBACKS_SUBMITTED -> IndicatorMeasure.events(Set.of(FEEDBACK_SUBMITTED));
      case ASSESSMENTS_SUBMITTED -> IndicatorMeasure.events(Set.of(ASSESSMENT_SUBMITTED));
    };
  }

  private static RetentionCohort cohort(LocalDate cohort, long[] activeActors) {
    long actors = activeActors[0];
    List<RetentionPeriod> periods =
        IntStream.range(1, activeActors.length)
            .mapToObj(
                offset ->
                    new RetentionPeriod(
                        offset, activeActors[offset], rate(activeActors[offset], actors)))
            .toList();
    return new RetentionCohort(cohort, actors, periods);
  }

  private static Double rateOfActivated(long count, Optional<Long> activatedAccounts) {
    return activatedAccounts.map(activated -> rate(count, activated)).orElse(null);
  }

  private static double rate(long count, long total) {
    return total == 0 ? 0 : (double) count / total;
  }

  private static void validate(IndicatorFilter filter) {
    if (filter.from() != null && filter.to() != null && filter.to().isBefore(filter.from())) {
      throw new BusinessException(EErrorCode.END_DATE_BEFORE_START_DATE);
    }
  }
}
