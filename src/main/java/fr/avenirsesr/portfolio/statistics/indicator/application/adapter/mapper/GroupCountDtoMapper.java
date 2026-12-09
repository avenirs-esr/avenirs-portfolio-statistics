package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.mapper;

import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto.GroupCountDTO;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.GroupCount;

public class GroupCountDtoMapper {

  public static final GroupCountDtoMapper INSTANCE = new GroupCountDtoMapper();

  private GroupCountDtoMapper() {}

  public GroupCountDTO toDTO(GroupCount groupCount) {
    return new GroupCountDTO(groupCount.group(), groupCount.value());
  }
}
