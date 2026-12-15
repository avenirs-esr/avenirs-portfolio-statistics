package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(
    requiredProperties = {"periodStart", "count"},
    description =
        "Count of a period starting at periodStart. The first and last periods only cover the"
            + " days between from and to, and no period is returned after the current day")
public record PeriodCountDTO(LocalDate periodStart, long count) {}
