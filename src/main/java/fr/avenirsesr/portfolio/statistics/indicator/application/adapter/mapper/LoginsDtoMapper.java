package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.mapper;

import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto.LoginsDTO;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.LoginIndicator;

public class LoginsDtoMapper {

  public static final LoginsDtoMapper INSTANCE = new LoginsDtoMapper();

  private LoginsDtoMapper() {}

  public LoginsDTO toDTO(LoginIndicator loginIndicator) {
    return new LoginsDTO(
        loginIndicator.logins(),
        loginIndicator.distinctUsers(),
        loginIndicator.connectionRate(),
        loginIndicator.averageLoginsPerUser());
  }
}
