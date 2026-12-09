package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(requiredProperties = {"period", "value"})
public record PeriodCountDTO(LocalDate period, long value) {}
