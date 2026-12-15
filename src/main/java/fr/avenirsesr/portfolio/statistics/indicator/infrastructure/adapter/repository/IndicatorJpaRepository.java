package fr.avenirsesr.portfolio.statistics.indicator.infrastructure.adapter.repository;

import fr.avenirsesr.portfolio.statistics.event.infrastructure.adapter.model.StatisticEventEntity;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface IndicatorJpaRepository extends Repository<StatisticEventEntity, UUID> {

  String SCOPE =
      """
      from {h-schema}statistic_event e
      where e.event_type in (:eventTypes)
        and (cast(:institutionId as text) is null
          or e.metadata ->> 'institutionId' = cast(:institutionId as text))
        and (cast(:programId as text) is null
          or e.metadata ->> 'programId' = cast(:programId as text))
        and (cast(:actorCategory as text) is null
          or e.actor_category = cast(:actorCategory as text))
      """;

  String PERIOD =
      """
        and (cast(:from as timestamptz) is null or e.occurred_at >= cast(:from as timestamptz))
        and (cast(:to as timestamptz) is null or e.occurred_at < cast(:to as timestamptz))
      """;

  String PERIOD_START =
      "cast(date_trunc(cast(:unit as text), e.occurred_at at time zone 'UTC') as date)";

  @Query(
      value = "select count(*) as events, count(distinct e.actor_id) as actors " + SCOPE + PERIOD,
      nativeQuery = true)
  CountRow measure(
      @Param("eventTypes") Collection<String> eventTypes,
      @Param("institutionId") String institutionId,
      @Param("programId") String programId,
      @Param("actorCategory") String actorCategory,
      @Param("from") Instant from,
      @Param("to") Instant to);

  @Query(
      value =
          "select e.event_type as label, count(*) as events, count(distinct e.actor_id) as actors "
              + SCOPE
              + PERIOD
              + "group by e.event_type",
      nativeQuery = true)
  List<GroupRow> countByEventType(
      @Param("eventTypes") Collection<String> eventTypes,
      @Param("institutionId") String institutionId,
      @Param("programId") String programId,
      @Param("actorCategory") String actorCategory,
      @Param("from") Instant from,
      @Param("to") Instant to);

  @Query(
      value =
          """
          select case cast(:groupBy as text)
                   when 'ACTOR_CATEGORY' then e.actor_category
                   when 'INSTITUTION' then e.metadata ->> 'institutionId'
                   when 'PROGRAM' then e.metadata ->> 'programId'
                 end as label,
                 count(*) as events,
                 count(distinct e.actor_id) as actors
          """
              + SCOPE
              + PERIOD
              + "group by 1 order by 1",
      nativeQuery = true)
  List<GroupRow> measureByGroup(
      @Param("groupBy") String groupBy,
      @Param("eventTypes") Collection<String> eventTypes,
      @Param("institutionId") String institutionId,
      @Param("programId") String programId,
      @Param("actorCategory") String actorCategory,
      @Param("from") Instant from,
      @Param("to") Instant to);

  @Query(
      value =
          "select "
              + PERIOD_START
              + " as period, count(*) as events, count(distinct e.actor_id) as actors "
              + SCOPE
              + PERIOD
              + "group by 1 order by 1",
      nativeQuery = true)
  List<PeriodRow> measureByPeriod(
      @Param("unit") String unit,
      @Param("eventTypes") Collection<String> eventTypes,
      @Param("institutionId") String institutionId,
      @Param("programId") String programId,
      @Param("actorCategory") String actorCategory,
      @Param("from") Instant from,
      @Param("to") Instant to);

  @Query(
      value =
          "with scoped as (select e.actor_id, e.occurred_at, "
              + PERIOD_START
              + " as period "
              + SCOPE
              + """
              ),
              cohorts as (
                select actor_id, cast(date_trunc(cast(:unit as text), first_seen at time zone 'UTC') as date) as cohort
                from (select actor_id, min(occurred_at) as first_seen from scoped group by actor_id) first_events
                where (cast(:from as timestamptz) is null or first_seen >= cast(:from as timestamptz))
                  and (cast(:to as timestamptz) is null or first_seen < cast(:to as timestamptz))
              )
              select c.cohort as cohort, s.period as period, count(distinct s.actor_id) as actors
              from cohorts c
              join scoped s on s.actor_id = c.actor_id and s.period >= c.cohort
              group by c.cohort, s.period
              order by c.cohort, s.period
              """,
      nativeQuery = true)
  List<CohortRow> findCohortActivities(
      @Param("unit") String unit,
      @Param("eventTypes") Collection<String> eventTypes,
      @Param("institutionId") String institutionId,
      @Param("programId") String programId,
      @Param("actorCategory") String actorCategory,
      @Param("from") Instant from,
      @Param("to") Instant to);

  interface CountRow {
    long getEvents();

    long getActors();
  }

  interface GroupRow extends CountRow {
    String getLabel();
  }

  interface PeriodRow extends CountRow {
    LocalDate getPeriod();
  }

  interface CohortRow {
    LocalDate getCohort();

    LocalDate getPeriod();

    long getActors();
  }
}
