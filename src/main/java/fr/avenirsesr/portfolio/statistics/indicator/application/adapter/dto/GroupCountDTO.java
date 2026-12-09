package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(requiredProperties = {"value"})
public record GroupCountDTO(String group, long value) {}
