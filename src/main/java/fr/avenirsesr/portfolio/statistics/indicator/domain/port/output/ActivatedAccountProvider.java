package fr.avenirsesr.portfolio.statistics.indicator.domain.port.output;

import fr.avenirsesr.portfolio.statistics.indicator.domain.model.IndicatorFilter;
import java.util.Optional;

public interface ActivatedAccountProvider {

  Optional<Long> countActivatedAccounts(IndicatorFilter filter);
}
