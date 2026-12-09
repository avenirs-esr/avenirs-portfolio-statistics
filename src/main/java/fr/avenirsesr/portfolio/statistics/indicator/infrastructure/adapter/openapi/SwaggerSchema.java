package fr.avenirsesr.portfolio.statistics.indicator.infrastructure.adapter.openapi;

import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EGranularity;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EGroupBy;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EIndicator;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import java.util.Arrays;

public final class SwaggerSchema {
  private SwaggerSchema() {}

  public static final Schema<String> indicatorSchema =
      new StringSchema()
          .name("EIndicator")
          ._enum(Arrays.stream(EIndicator.values()).map(Enum::name).toList())
          .description("Enum for indicator");
  public static final Schema<String> granularitySchema =
      new StringSchema()
          .name("EGranularity")
          ._enum(Arrays.stream(EGranularity.values()).map(Enum::name).toList())
          .description("Enum for indicator granularity");
  public static final Schema<String> groupBySchema =
      new StringSchema()
          .name("EGroupBy")
          ._enum(Arrays.stream(EGroupBy.values()).map(Enum::name).toList())
          .description("Enum for indicator grouping");
}
