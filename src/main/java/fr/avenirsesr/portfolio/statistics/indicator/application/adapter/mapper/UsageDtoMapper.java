package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.mapper;

import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto.UsageDTO;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.UsageIndicator;

public class UsageDtoMapper {

  public static final UsageDtoMapper INSTANCE = new UsageDtoMapper();

  private UsageDtoMapper() {}

  public UsageDTO toDTO(UsageIndicator usageIndicator) {
    return new UsageDTO(
        usageIndicator.activitiesPublished(),
        usageIndicator.skillsAdded(),
        usageIndicator.tracesCreated(),
        usageIndicator.feedbacksRequested(),
        usageIndicator.feedbacksSubmitted(),
        usageIndicator.feedbackCompletionRate(),
        usageIndicator.assessmentsSubmitted());
  }
}
