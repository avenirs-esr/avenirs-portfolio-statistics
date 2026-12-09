package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(requiredProperties = {"activeUsers", "engagedUsers", "engagementRate"})
public record EngagementDTO(long activeUsers, long engagedUsers, double engagementRate) {}
