package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(requiredProperties = {"logins", "distinctUsers", "averageLoginsPerUser"})
public record LoginsDTO(
    long logins,
    long distinctUsers,
    @Schema(
            description =
                "distinctUsers / activated accounts, null when the activated accounts cannot be"
                    + " read from the back-office (not configured, unavailable or timed out) or"
                    + " when no account is activated")
        Double connectionRate,
    double averageLoginsPerUser) {}
