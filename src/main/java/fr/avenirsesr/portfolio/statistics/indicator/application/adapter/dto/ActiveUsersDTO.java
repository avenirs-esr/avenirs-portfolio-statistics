package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(requiredProperties = {"activeUsers"})
public record ActiveUsersDTO(long activeUsers, Long activatedAccounts, Double activeRate) {}
