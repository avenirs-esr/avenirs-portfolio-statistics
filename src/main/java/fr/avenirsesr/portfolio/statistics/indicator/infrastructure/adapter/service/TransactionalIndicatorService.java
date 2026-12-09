package fr.avenirsesr.portfolio.statistics.indicator.infrastructure.adapter.service;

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
import fr.avenirsesr.portfolio.statistics.indicator.domain.port.input.IndicatorService;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@AllArgsConstructor
@Transactional(readOnly = true)
public class TransactionalIndicatorService implements IndicatorService {
  private final IndicatorService delegate;

  @Override
  public ActiveUsersIndicator activeUsers(IndicatorFilter filter) {
    return delegate.activeUsers(filter);
  }

  @Override
  public LoginIndicator logins(IndicatorFilter filter) {
    return delegate.logins(filter);
  }

  @Override
  public EngagementIndicator engagement(IndicatorFilter filter) {
    return delegate.engagement(filter);
  }

  @Override
  public List<RetentionCohort> retention(
      IndicatorFilter filter, EGranularity granularity, int periods) {
    return delegate.retention(filter, granularity, periods);
  }

  @Override
  public UsageIndicator usages(IndicatorFilter filter) {
    return delegate.usages(filter);
  }

  @Override
  public List<GroupCount> breakdown(
      IndicatorFilter filter, EIndicator indicator, EGroupBy groupBy) {
    return delegate.breakdown(filter, indicator, groupBy);
  }

  @Override
  public List<PeriodCount> series(
      IndicatorFilter filter, EIndicator indicator, EGranularity granularity) {
    return delegate.series(filter, indicator, granularity);
  }
}
