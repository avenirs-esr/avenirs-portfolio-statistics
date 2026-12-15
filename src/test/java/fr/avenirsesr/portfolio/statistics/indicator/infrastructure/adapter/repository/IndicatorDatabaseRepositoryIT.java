package fr.avenirsesr.portfolio.statistics.indicator.infrastructure.adapter.repository;

import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.ACTIVITY_PUBLISHED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.FEEDBACK_REQUESTED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.FEEDBACK_SUBMITTED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.TRACE_CREATED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.USER_LOGGED_IN;
import static org.assertj.core.api.Assertions.assertThat;

import fr.avenirsesr.portfolio.common.data.domain.model.enums.EUserCategory;
import fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType;
import fr.avenirsesr.portfolio.common.testutils.BddLogger;
import fr.avenirsesr.portfolio.statistics.event.domain.port.output.repository.StatisticEventRepository;
import fr.avenirsesr.portfolio.statistics.event.infrastructure.fixture.StatisticEventFixture;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.CohortActivity;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.GroupCount;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.IndicatorFilter;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.IndicatorMeasure;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.PeriodCount;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EGranularity;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EGroupBy;
import fr.avenirsesr.portfolio.statistics.shared.infrastructure.PostgresContainerConfigurationTest;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class IndicatorDatabaseRepositoryIT extends PostgresContainerConfigurationTest {

  private static final UUID INSTITUTION_ID = UUID.randomUUID();
  private static final UUID OTHER_INSTITUTION_ID = UUID.randomUUID();
  private static final UUID PROGRAM_ID = UUID.randomUUID();
  private static final String ALICE = "alice";
  private static final String BOB = "bob";
  private static final String CAROL = "carol";
  private static final String DAVE = "dave";
  private static final IndicatorFilter FIRST_QUARTER =
      new IndicatorFilter(
          LocalDate.parse("2026-01-01"), LocalDate.parse("2026-03-31"), INSTITUTION_ID, null, null);
  private static final IndicatorMeasure LOGINS =
      IndicatorMeasure.countEvents(Set.of(USER_LOGGED_IN));

  @Autowired private IndicatorDatabaseRepository repository;
  @Autowired private StatisticEventRepository statisticEventRepository;
  @Autowired private EntityManager entityManager;

  @BeforeEach
  void setupGiven() {
    BddLogger.given(
        "students alice and bob, staff carol in the institution, and student dave in another one");
    event(ALICE, EUserCategory.STUDENT, USER_LOGGED_IN, "2026-01-05T08:00:00Z", true);
    event(ALICE, EUserCategory.STUDENT, USER_LOGGED_IN, "2026-01-06T08:00:00Z", true);
    event(ALICE, EUserCategory.STUDENT, TRACE_CREATED, "2026-01-06T09:00:00Z", true);
    event(BOB, EUserCategory.STUDENT, USER_LOGGED_IN, "2026-01-07T08:00:00Z", false);
    event(CAROL, EUserCategory.STAFF, FEEDBACK_REQUESTED, "2026-01-08T08:00:00Z", false);
    event(ALICE, EUserCategory.STUDENT, USER_LOGGED_IN, "2026-02-10T08:00:00Z", true);
    event(CAROL, EUserCategory.STAFF, FEEDBACK_SUBMITTED, "2026-02-11T08:00:00Z", false);
    event(BOB, EUserCategory.STUDENT, USER_LOGGED_IN, "2026-03-02T08:00:00Z", false);
    statisticEventRepository.save(
        StatisticEventFixture.create()
            .withActorId(DAVE)
            .withEventType(ACTIVITY_PUBLISHED)
            .withOccurredAt(Instant.parse("2026-01-09T08:00:00Z"))
            .withInstitutionId(OTHER_INSTITUTION_ID)
            .toModel());
    entityManager.flush();
  }

  @Nested
  class WhenCountingTotals {

    @Test
    void thenActorsAndEventsShouldBeCountedWithinTheFilters() {
      BddLogger.when("counting over the first quarter of the institution");
      BddLogger.then("distinct actors, events and types are counted in the scope only");
      assertThat(repository.measure(FIRST_QUARTER, IndicatorMeasure.countDistinctActors(Set.of())))
          .isEqualTo(3);
      assertThat(repository.measure(FIRST_QUARTER, LOGINS)).isEqualTo(5);
      assertThat(
              repository.measure(
                  FIRST_QUARTER, IndicatorMeasure.countDistinctActors(Set.of(USER_LOGGED_IN))))
          .isEqualTo(2);
      assertThat(
              repository.measure(
                  FIRST_QUARTER,
                  IndicatorMeasure.countDistinctActors(Set.of(TRACE_CREATED, FEEDBACK_REQUESTED))))
          .isEqualTo(2);
    }

    @Test
    void thenTheProgramCategoryAndPeriodShouldFilter() {
      BddLogger.when("counting with a program, a category or a shorter period");
      BddLogger.then("each filter narrows the count");
      assertThat(
              repository.measure(new IndicatorFilter(null, null, null, PROGRAM_ID, null), LOGINS))
          .isEqualTo(3);
      assertThat(
              repository.measure(
                  new IndicatorFilter(null, null, null, null, EUserCategory.STUDENT),
                  IndicatorMeasure.countDistinctActors(Set.of())))
          .isEqualTo(3);
      assertThat(
              repository.measure(
                  new IndicatorFilter(
                      null, LocalDate.parse("2026-01-31"), INSTITUTION_ID, null, null),
                  LOGINS))
          .isEqualTo(3);
    }

    @Test
    void thenTheEventsShouldBeCountedByType() {
      BddLogger.when("counting the usage events by type");
      Map<EStatisticEventType, Long> counts =
          repository.countByEventType(
              FIRST_QUARTER,
              Set.of(TRACE_CREATED, FEEDBACK_REQUESTED, FEEDBACK_SUBMITTED, ACTIVITY_PUBLISHED));

      BddLogger.then("only the types with events are returned");
      assertThat(counts)
          .containsExactlyInAnyOrderEntriesOf(
              Map.of(TRACE_CREATED, 1L, FEEDBACK_REQUESTED, 1L, FEEDBACK_SUBMITTED, 1L));
    }
  }

  @Nested
  class WhenGrouping {

    @Test
    void thenTheActorsShouldBeSplitByCategory() {
      BddLogger.when("splitting the active users by actor category");
      BddLogger.then("each category holds its distinct actors");
      assertThat(
              repository.measureByGroup(
                  FIRST_QUARTER,
                  IndicatorMeasure.countDistinctActors(Set.of()),
                  EGroupBy.ACTOR_CATEGORY))
          .containsExactly(new GroupCount("STAFF", 1), new GroupCount("STUDENT", 2));
    }

    @Test
    void thenTheEventsWithoutProgramShouldFallInANullGroup() {
      BddLogger.when("splitting the logins by program");
      BddLogger.then("the logins without program are grouped under null");
      assertThat(repository.measureByGroup(FIRST_QUARTER, LOGINS, EGroupBy.PROGRAM))
          .containsExactly(
              new GroupCount(PROGRAM_ID.toString(), 3), new GroupCount(GroupCount.UNKNOWN, 2));
    }

    @Test
    void thenTheEventsShouldBeCountedByMonth() {
      BddLogger.when("counting the logins by month");
      BddLogger.then("each month starts on its first day");
      assertThat(repository.measureByPeriod(FIRST_QUARTER, LOGINS, EGranularity.MONTH))
          .containsExactly(
              new PeriodCount(LocalDate.parse("2026-01-01"), 3),
              new PeriodCount(LocalDate.parse("2026-02-01"), 1),
              new PeriodCount(LocalDate.parse("2026-03-01"), 1));
    }

    @Test
    void thenTheActorsShouldBeFollowedFromTheirCohort() {
      BddLogger.when("reading the monthly activity of each cohort");
      BddLogger.then("the january cohort is followed in february and march");
      assertThat(repository.findCohortActivities(FIRST_QUARTER, EGranularity.MONTH))
          .containsExactly(
              new CohortActivity(LocalDate.parse("2026-01-01"), LocalDate.parse("2026-01-01"), 3),
              new CohortActivity(LocalDate.parse("2026-01-01"), LocalDate.parse("2026-02-01"), 2),
              new CohortActivity(LocalDate.parse("2026-01-01"), LocalDate.parse("2026-03-01"), 1));
    }
  }

  private void event(
      String actorId,
      EUserCategory category,
      EStatisticEventType type,
      String occurredAt,
      boolean inProgram) {
    var fixture =
        StatisticEventFixture.create()
            .withActorId(actorId)
            .withActorCategory(category)
            .withEventType(type)
            .withOccurredAt(Instant.parse(occurredAt))
            .withInstitutionId(INSTITUTION_ID);
    statisticEventRepository.save(
        (inProgram ? fixture.withProgramId(PROGRAM_ID) : fixture).toModel());
  }
}
