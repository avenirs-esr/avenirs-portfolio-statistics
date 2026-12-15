package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(requiredProperties = {"group", "count"})
public record GroupCountDTO(
    @Schema(
            description =
                "Value of the grouping criterion, UNKNOWN when the event does not carry it")
        String group,
    long count) {}
