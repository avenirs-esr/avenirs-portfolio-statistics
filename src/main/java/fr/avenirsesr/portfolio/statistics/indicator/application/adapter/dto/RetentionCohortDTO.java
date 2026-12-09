package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.List;

@Schema(requiredProperties = {"cohort", "actors", "periods"})
public record RetentionCohortDTO(LocalDate cohort, long actors, List<RetentionPeriodDTO> periods) {}
