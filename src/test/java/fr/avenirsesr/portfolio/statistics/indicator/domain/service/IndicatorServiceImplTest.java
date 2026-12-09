package fr.avenirsesr.portfolio.statistics.indicator.domain.service;

import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.FEEDBACK_REQUESTED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.FEEDBACK_SUBMITTED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.USER_LOGGED_IN;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import fr.avenirsesr.portfolio.common.error.domain.exception.BusinessException;
import fr.avenirsesr.portfolio.common.error.domain.model.enums.EErrorCode;
import fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType;
import fr.avenirsesr.portfolio.common.testutils.BddLogger;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.ActiveUsersIndicator;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.CohortActivity;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.IndicatorFilter;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.IndicatorMeasure;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.LoginIndicator;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.PeriodCount;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.RetentionCohort;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.RetentionCohort.RetentionPeriod;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EGranularity;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EGroupBy;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EIndicator;
import fr.avenirsesr.portfolio.statistics.indicator.domain.port.output.ActivatedAccountProvider;
import fr.avenirsesr.portfolio.statistics.indicator.domain.port.output.repository.IndicatorRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IndicatorServiceImplTest {

  private static final IndicatorFilter FILTER =
      new IndicatorFilter(
          LocalDate.parse("2026-01-01"), LocalDate.parse("2026-03-31"), null, null, null);
  private static final IndicatorMeasure ACTIVE_USERS = IndicatorMeasure.actors(Set.of());
  private static final IndicatorMeasure LOGINS = IndicatorMeasure.events(Set.of(USER_LOGGED_IN));
  private static final IndicatorMeasure LOGGED_IN_USERS =
      IndicatorMeasure.actors(Set.of(USER_LOGGED_IN));
  private static final Set<EStatisticEventType> ENGAGEMENT_TYPES =
      IndicatorServiceImpl.ENGAGEMENT_EVENT_TYPES;

  @Mock private IndicatorRepository indicatorRepository;
  @Mock private ActivatedAccountProvider activatedAccountProvider;

  private IndicatorServiceImpl service;

  @BeforeEach
  void setupGiven() {
    BddLogger.given("the indicator service");
    service = new IndicatorServiceImpl(indicatorRepository, activatedAccountProvider);
  }

  @Nested
  class WhenComputingTheActiveUsers {

    @Test
    void thenTheRateShouldUseTheActivatedAccounts() {
      BddLogger.when("2 active users out of 8 activated accounts");
      when(indicatorRepository.count(FILTER, ACTIVE_USERS)).thenReturn(2L);
      when(activatedAccountProvider.countActivatedAccounts(FILTER)).thenReturn(Optional.of(8L));

      BddLogger.then("the active rate is 25%");
      assertThat(service.activeUsers(FILTER)).isEqualTo(new ActiveUsersIndicator(2, 8L, 0.25));
    }

    @Test
    void thenTheRateShouldBeNullWhenTheBackOfficeIsUnavailable() {
      BddLogger.when("the activated accounts cannot be read");
      when(indicatorRepository.count(FILTER, ACTIVE_USERS)).thenReturn(2L);
      when(activatedAccountProvider.countActivatedAccounts(FILTER)).thenReturn(Optional.empty());

      BddLogger.then("the volume is returned with a null rate");
      assertThat(service.activeUsers(FILTER)).isEqualTo(new ActiveUsersIndicator(2, null, null));
    }
  }

  @Nested
  class WhenComputingTheLogins {

    @Test
    void thenTheFrequencyAndConnectionRateShouldBeComputed() {
      BddLogger.when("6 logins by 2 users out of 4 activated accounts");
      when(indicatorRepository.count(FILTER, LOGINS)).thenReturn(6L);
      when(indicatorRepository.count(FILTER, LOGGED_IN_USERS)).thenReturn(2L);
      when(activatedAccountProvider.countActivatedAccounts(FILTER)).thenReturn(Optional.of(4L));

      BddLogger.then("each user logged in 3 times and half of the accounts connected");
      assertThat(service.logins(FILTER)).isEqualTo(new LoginIndicator(6, 2, 0.5, 3));
    }
  }

  @Nested
  class WhenComputingTheEngagement {

    @Test
    void thenTheConfiguredEventTypesShouldDefineTheEngagedUsers() {
      BddLogger.when("1 of 4 active users acted on the configured types");
      when(indicatorRepository.count(FILTER, ACTIVE_USERS)).thenReturn(4L);
      when(indicatorRepository.count(FILTER, IndicatorMeasure.actors(ENGAGEMENT_TYPES)))
          .thenReturn(1L);

      BddLogger.then("the engagement rate is 25%");
      assertThat(service.engagement(FILTER).engagementRate()).isEqualTo(0.25);
    }
  }

  @Nested
  class WhenComputingTheUsages {

    @Test
    void thenMissingTypesShouldBeZeroAndTheFeedbackCompletionComputed() {
      BddLogger.when("4 feedbacks requested and 1 submitted");
      when(indicatorRepository.countByEventType(any(), any()))
          .thenReturn(Map.of(FEEDBACK_REQUESTED, 4L, FEEDBACK_SUBMITTED, 1L));

      var usages = service.usages(FILTER);

      BddLogger.then("the completion rate is 25% and the other usages are 0");
      assertThat(usages.feedbackCompletionRate()).isEqualTo(0.25);
      assertThat(usages.tracesCreated()).isZero();
      assertThat(usages.activitiesPublished()).isZero();
    }
  }

  @Nested
  class WhenComputingTheRetention {

    @Test
    void thenEachCohortShouldBeFollowedOnTheRequestedPeriods() {
      BddLogger.when("a january cohort of 4 actors is followed on 2 months");
      LocalDate january = LocalDate.parse("2026-01-01");
      when(indicatorRepository.cohortActivity(FILTER, EGranularity.MONTH))
          .thenReturn(
              List.of(
                  new CohortActivity(january, january, 4),
                  new CohortActivity(january, LocalDate.parse("2026-03-01"), 1),
                  new CohortActivity(january, LocalDate.parse("2026-04-01"), 1)));

      BddLogger.then("february is 0, march 25%, and april is beyond the requested periods");
      assertThat(service.retention(FILTER, EGranularity.MONTH, 2))
          .containsExactly(
              new RetentionCohort(
                  january,
                  4,
                  List.of(new RetentionPeriod(1, 0, 0), new RetentionPeriod(2, 1, 0.25))));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, IndicatorServiceImpl.MAX_RETENTION_PERIODS + 1})
    void thenAnInvalidNumberOfPeriodsShouldBeRejected(int periods) {
      BddLogger.when("the number of periods is " + periods);
      BddLogger.then("the request is rejected without querying");
      assertThatThrownBy(() -> service.retention(FILTER, EGranularity.WEEK, periods))
          .isInstanceOf(BusinessException.class);
      verifyNoInteractions(indicatorRepository);
    }
  }

  @Nested
  class WhenComputingASeries {

    @Test
    void thenThePeriodsWithoutEventShouldBeZero() {
      BddLogger.when("only february has logins in the first quarter");
      when(indicatorRepository.countByPeriod(FILTER, LOGINS, EGranularity.MONTH))
          .thenReturn(List.of(new PeriodCount(LocalDate.parse("2026-02-01"), 3)));

      BddLogger.then("january and march are returned with 0");
      assertThat(service.series(FILTER, EIndicator.LOGINS, EGranularity.MONTH))
          .containsExactly(
              new PeriodCount(LocalDate.parse("2026-01-01"), 0),
              new PeriodCount(LocalDate.parse("2026-02-01"), 3),
              new PeriodCount(LocalDate.parse("2026-03-01"), 0));
    }

    @Test
    void thenTheEngagedUsersShouldUseTheConfiguredTypes() {
      BddLogger.when("the engaged users are broken down by actor category");
      service.breakdown(FILTER, EIndicator.ENGAGED_USERS, EGroupBy.ACTOR_CATEGORY);

      BddLogger.then("the configured engagement types are counted");
      verify(indicatorRepository)
          .countByGroup(FILTER, IndicatorMeasure.actors(ENGAGEMENT_TYPES), EGroupBy.ACTOR_CATEGORY);
    }
  }

  @Nested
  class WhenTheEndDateIsBeforeTheStartDate {

    @Test
    void thenTheRequestShouldBeRejected() {
      BddLogger.when("the period ends before it starts");
      var filter =
          new IndicatorFilter(
              LocalDate.parse("2026-03-01"), LocalDate.parse("2026-01-01"), null, null, null);

      BddLogger.then("END_DATE_BEFORE_START_DATE is raised");
      assertThatThrownBy(() -> service.usages(filter))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(EErrorCode.END_DATE_BEFORE_START_DATE);
    }
  }
}
