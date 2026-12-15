package fr.avenirsesr.portfolio.statistics.indicator.domain.model;

public record GroupCount(String group, long count) {

  public static final String UNKNOWN = "UNKNOWN";

  public GroupCount {
    group = group == null ? UNKNOWN : group;
  }
}
