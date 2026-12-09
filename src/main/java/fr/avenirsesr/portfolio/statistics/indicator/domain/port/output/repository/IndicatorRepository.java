package fr.avenirsesr.portfolio.statistics.indicator.domain.port.output.repository;

import fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.CohortActivity;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.GroupCount;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.IndicatorFilter;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.IndicatorMeasure;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.PeriodCount;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EGranularity;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EGroupBy;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface IndicatorRepository {

  long count(IndicatorFilter filter, IndicatorMeasure measure);

  Map<EStatisticEventType, Long> countByEventType(
      IndicatorFilter filter, Set<EStatisticEventType> eventTypes);

  List<GroupCount> countByGroup(IndicatorFilter filter, IndicatorMeasure measure, EGroupBy groupBy);

  List<PeriodCount> countByPeriod(
      IndicatorFilter filter, IndicatorMeasure measure, EGranularity granularity);

  List<CohortActivity> cohortActivity(IndicatorFilter filter, EGranularity granularity);
}
