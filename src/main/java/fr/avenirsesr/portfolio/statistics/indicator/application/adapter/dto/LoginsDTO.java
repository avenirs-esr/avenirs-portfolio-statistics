package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(requiredProperties = {"logins", "distinctUsers", "averageLoginsPerUser"})
public record LoginsDTO(
    long logins, long distinctUsers, Double connectionRate, double averageLoginsPerUser) {}
