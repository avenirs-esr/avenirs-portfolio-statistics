package fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums;

import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.ACTIVITY_PUBLISHED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.ASSESSMENT_SUBMITTED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.FEEDBACK_REQUESTED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.FEEDBACK_SUBMITTED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.SKILL_ADDED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.TRACE_CREATED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.USER_LOGGED_IN;
import static fr.avenirsesr.portfolio.statistics.indicator.domain.model.IndicatorMeasure.countDistinctActors;
import static fr.avenirsesr.portfolio.statistics.indicator.domain.model.IndicatorMeasure.countEvents;

import fr.avenirsesr.portfolio.statistics.indicator.domain.model.IndicatorMeasure;
import java.util.Set;
import lombok.Getter;

@Getter
public enum EMetric {
  ACTIVE_USERS(countDistinctActors(Set.of())),
  LOGINS(countEvents(Set.of(USER_LOGGED_IN))),
  LOGGED_IN_USERS(countDistinctActors(Set.of(USER_LOGGED_IN))),
  ENGAGED_USERS(
      countDistinctActors(
          Set.of(
              ACTIVITY_PUBLISHED,
              SKILL_ADDED,
              TRACE_CREATED,
              FEEDBACK_REQUESTED,
              FEEDBACK_SUBMITTED,
              ASSESSMENT_SUBMITTED))),
  ACTIVITIES_PUBLISHED(countEvents(Set.of(ACTIVITY_PUBLISHED))),
  SKILLS_ADDED(countEvents(Set.of(SKILL_ADDED))),
  TRACES_CREATED(countEvents(Set.of(TRACE_CREATED))),
  FEEDBACKS_REQUESTED(countEvents(Set.of(FEEDBACK_REQUESTED))),
  FEEDBACKS_SUBMITTED(countEvents(Set.of(FEEDBACK_SUBMITTED))),
  ASSESSMENTS_SUBMITTED(countEvents(Set.of(ASSESSMENT_SUBMITTED)));

  private final IndicatorMeasure measure;

  EMetric(IndicatorMeasure measure) {
    this.measure = measure;
  }
}
