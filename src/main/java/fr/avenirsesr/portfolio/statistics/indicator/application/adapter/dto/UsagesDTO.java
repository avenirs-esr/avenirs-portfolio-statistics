package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
    requiredProperties = {
      "activitiesPublished",
      "skillsAdded",
      "tracesCreated",
      "feedbacksRequested",
      "feedbacksSubmitted",
      "feedbackCompletionRate",
      "assessmentsSubmitted"
    })
public record UsagesDTO(
    long activitiesPublished,
    long skillsAdded,
    long tracesCreated,
    long feedbacksRequested,
    long feedbacksSubmitted,
    double feedbackCompletionRate,
    long assessmentsSubmitted) {}
