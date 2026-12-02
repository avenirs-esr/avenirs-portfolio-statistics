package fr.avenirsesr.portfolio.statistics.event.infrastructure.adapter.mapper;

import fr.avenirsesr.portfolio.common.data.infrastructure.adapter.mapper.Mapper;
import fr.avenirsesr.portfolio.statistics.event.domain.model.StatisticEvent;
import fr.avenirsesr.portfolio.statistics.event.infrastructure.adapter.model.StatisticEventEntity;

public class StatisticEventMapper implements Mapper<StatisticEventEntity, StatisticEvent> {

  public static final StatisticEventMapper INSTANCE = new StatisticEventMapper();

  @Override
  public StatisticEventEntity fromDomain(StatisticEvent event) {
    return StatisticEventEntity.of(
        event.getId(),
        event.getCreatedAt(),
        event.getUpdatedAt(),
        event.getActorId(),
        event.getEventType(),
        event.getOccurredAt(),
        event.getActorCategory(),
        event.getObjectType(),
        event.getObjectId(),
        event.getMetadata());
  }

  @Override
  public StatisticEvent toDomain(StatisticEventEntity entity) {
    return StatisticEvent.toDomain(
        entity.getId(),
        entity.getCreatedAt(),
        entity.getUpdatedAt(),
        entity.getActorId(),
        entity.getEventType(),
        entity.getOccurredAt(),
        entity.getActorCategory(),
        entity.getObjectType(),
        entity.getObjectId(),
        entity.getMetadata());
  }
}
