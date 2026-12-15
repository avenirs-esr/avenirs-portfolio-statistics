package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.List;

@Schema(
    requiredProperties = {"cohortStart", "cohortSize", "retentionPeriods"},
    description =
        "Actors first seen in the period starting at cohortStart, followed on the elapsed"
            + " periods only")
public record RetentionCohortDTO(
    LocalDate cohortStart, long cohortSize, List<RetentionPeriodDTO> retentionPeriods) {}
