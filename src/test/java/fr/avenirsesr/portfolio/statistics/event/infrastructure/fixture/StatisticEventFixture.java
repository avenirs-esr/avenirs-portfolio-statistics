package fr.avenirsesr.portfolio.statistics.event.infrastructure.fixture;

import fr.avenirsesr.portfolio.common.data.domain.model.enums.EUserCategory;
import fr.avenirsesr.portfolio.common.statistic.domain.model.StatisticEventMetadataKeys;
import fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType;
import fr.avenirsesr.portfolio.common.statistic.domain.service.StatisticActorIdGenerator;
import fr.avenirsesr.portfolio.statistics.event.domain.model.StatisticEvent;
import fr.avenirsesr.portfolio.statistics.event.domain.model.StatisticEventData;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class StatisticEventFixture {
  private static final StatisticActorIdGenerator ACTOR_ID_GENERATOR =
      new StatisticActorIdGenerator("fixture-secret");

  private UUID eventId;
  private EStatisticEventType eventType = EStatisticEventType.TRACE_CREATED;
  private String actorId = ACTOR_ID_GENERATOR.generate(UUID.randomUUID() + "@univ.fr");
  private EUserCategory actorCategory = EUserCategory.STUDENT;
  private Instant occurredAt = Instant.parse("2026-11-20T10:00:00Z");
  private String objectType = "TRACE";
  private UUID objectId = UUID.randomUUID();
  private Map<String, Object> metadata = Map.of("traceType", "FILE");

  public static StatisticEventFixture create() {
    return new StatisticEventFixture();
  }

  public StatisticEventFixture withEventId(UUID eventId) {
    this.eventId = eventId;
    return this;
  }

  public StatisticEventFixture withEventType(EStatisticEventType eventType) {
    this.eventType = eventType;
    return this;
  }

  public StatisticEventFixture withActorId(String actorId) {
    this.actorId = actorId;
    return this;
  }

  public StatisticEventFixture withActorCategory(EUserCategory actorCategory) {
    this.actorCategory = actorCategory;
    return this;
  }

  public StatisticEventFixture withOccurredAt(Instant occurredAt) {
    this.occurredAt = occurredAt;
    return this;
  }

  public StatisticEventFixture withInstitutionId(UUID institutionId) {
    var attached = new HashMap<String, Object>(metadata == null ? Map.of() : metadata);
    if (institutionId == null) {
      attached.remove(StatisticEventMetadataKeys.INSTITUTION_ID);
    } else {
      attached.put(StatisticEventMetadataKeys.INSTITUTION_ID, institutionId.toString());
    }
    this.metadata = attached;
    return this;
  }

  public StatisticEventFixture withProgramId(UUID programId) {
    var attached = new HashMap<String, Object>(metadata == null ? Map.of() : metadata);
    attached.put(StatisticEventMetadataKeys.PROGRAM_ID, programId.toString());
    this.metadata = attached;
    return this;
  }

  public StatisticEventFixture withMetadata(Map<String, Object> metadata) {
    this.metadata = metadata;
    return this;
  }

  public StatisticEventData toData() {
    return new StatisticEventData(
        eventId, eventType, actorId, actorCategory, occurredAt, objectType, objectId, metadata);
  }

  public StatisticEvent toModel() {
    return StatisticEvent.create(toData());
  }
}
