package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.mapper;

import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto.UsagesDTO;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.UsageIndicator;

public class UsagesDtoMapper {

  public static final UsagesDtoMapper INSTANCE = new UsagesDtoMapper();

  private UsagesDtoMapper() {}

  public UsagesDTO toDTO(UsageIndicator usageIndicator) {
    return new UsagesDTO(
        usageIndicator.activitiesPublished(),
        usageIndicator.skillsAdded(),
        usageIndicator.tracesCreated(),
        usageIndicator.feedbacksRequested(),
        usageIndicator.feedbacksSubmitted(),
        usageIndicator.feedbackCompletionRate(),
        usageIndicator.assessmentsSubmitted());
  }
}
