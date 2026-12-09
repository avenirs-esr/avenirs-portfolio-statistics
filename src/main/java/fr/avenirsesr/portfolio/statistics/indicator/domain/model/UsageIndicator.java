package fr.avenirsesr.portfolio.statistics.indicator.domain.model;

public record UsageIndicator(
    long activitiesPublished,
    long skillsAdded,
    long tracesCreated,
    long feedbacksRequested,
    long feedbacksSubmitted,
    double feedbackCompletionRate,
    long assessmentsSubmitted) {}
