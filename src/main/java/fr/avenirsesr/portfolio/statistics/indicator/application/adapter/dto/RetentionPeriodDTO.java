package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(requiredProperties = {"offset", "activeActors", "retentionRate"})
public record RetentionPeriodDTO(int offset, long activeActors, double retentionRate) {}
