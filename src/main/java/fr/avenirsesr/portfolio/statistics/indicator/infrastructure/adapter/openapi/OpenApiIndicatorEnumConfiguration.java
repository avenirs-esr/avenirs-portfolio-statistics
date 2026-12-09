package fr.avenirsesr.portfolio.statistics.indicator.infrastructure.adapter.openapi;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiIndicatorEnumConfiguration {
  @Bean
  public OpenApiCustomizer indicatorEnumCustomizer() {
    return openApi ->
        openApi
            .getComponents()
            .addSchemas("EIndicator", SwaggerSchema.indicatorSchema)
            .addSchemas("EGranularity", SwaggerSchema.granularitySchema)
            .addSchemas("EGroupBy", SwaggerSchema.groupBySchema);
  }
}
