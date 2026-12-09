package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.mapper;

import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto.EngagementDTO;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.EngagementIndicator;

public class EngagementDtoMapper {

  public static final EngagementDtoMapper INSTANCE = new EngagementDtoMapper();

  private EngagementDtoMapper() {}

  public EngagementDTO toDTO(EngagementIndicator engagementIndicator) {
    return new EngagementDTO(
        engagementIndicator.activeUsers(),
        engagementIndicator.engagedUsers(),
        engagementIndicator.engagementRate());
  }
}
