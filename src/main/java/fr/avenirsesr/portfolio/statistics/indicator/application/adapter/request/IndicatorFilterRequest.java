package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.request;

import fr.avenirsesr.portfolio.common.data.domain.model.enums.EUserCategory;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.IndicatorFilter;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;

public record IndicatorFilterRequest(
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
    UUID institutionId,
    UUID programId,
    @Schema(ref = "#/components/schemas/EUserCategory") EUserCategory actorCategory) {

  public IndicatorFilter toDomain() {
    return new IndicatorFilter(from, to, institutionId, programId, actorCategory);
  }
}
