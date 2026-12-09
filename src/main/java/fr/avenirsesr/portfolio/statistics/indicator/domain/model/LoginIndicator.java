package fr.avenirsesr.portfolio.statistics.indicator.domain.model;

public record LoginIndicator(
    long logins, long distinctUsers, Double connectionRate, double averageLoginsPerUser) {}
