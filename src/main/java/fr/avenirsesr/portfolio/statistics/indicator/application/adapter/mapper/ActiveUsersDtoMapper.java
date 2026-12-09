package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.mapper;

import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto.ActiveUsersDTO;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.ActiveUsersIndicator;

public class ActiveUsersDtoMapper {

  public static final ActiveUsersDtoMapper INSTANCE = new ActiveUsersDtoMapper();

  private ActiveUsersDtoMapper() {}

  public ActiveUsersDTO toDTO(ActiveUsersIndicator activeUsersIndicator) {
    return new ActiveUsersDTO(
        activeUsersIndicator.activeUsers(),
        activeUsersIndicator.activatedAccounts(),
        activeUsersIndicator.activeRate());
  }
}
