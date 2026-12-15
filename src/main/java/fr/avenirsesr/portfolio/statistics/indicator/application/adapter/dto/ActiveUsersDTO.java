package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(requiredProperties = {"activeUsers"})
public record ActiveUsersDTO(
    long activeUsers,
    @Schema(
            description =
                "Number of activated accounts, null when the activated accounts cannot be read from"
                    + " the back-office (not configured, unavailable or timed out)")
        Long activatedAccounts,
    @Schema(
            description =
                "activeUsers / activatedAccounts, null when the activated accounts cannot be read"
                    + " from the back-office (not configured, unavailable or timed out) or when no"
                    + " account is activated")
        Double activeRate) {}
