package fr.avenirsesr.portfolio.statistics.indicator.domain.port.input;

import fr.avenirsesr.portfolio.statistics.indicator.domain.model.ActiveUsersIndicator;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.EngagementIndicator;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.GroupCount;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.IndicatorFilter;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.LoginIndicator;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.PeriodCount;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.RetentionCohort;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.UsageIndicator;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EGranularity;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EGroupBy;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EIndicator;
import java.util.List;

public interface IndicatorService {

  ActiveUsersIndicator activeUsers(IndicatorFilter filter);

  LoginIndicator logins(IndicatorFilter filter);

  EngagementIndicator engagement(IndicatorFilter filter);

  List<RetentionCohort> retention(IndicatorFilter filter, EGranularity granularity, int periods);

  UsageIndicator usages(IndicatorFilter filter);

  List<GroupCount> breakdown(IndicatorFilter filter, EIndicator indicator, EGroupBy groupBy);

  List<PeriodCount> series(IndicatorFilter filter, EIndicator indicator, EGranularity granularity);
}
