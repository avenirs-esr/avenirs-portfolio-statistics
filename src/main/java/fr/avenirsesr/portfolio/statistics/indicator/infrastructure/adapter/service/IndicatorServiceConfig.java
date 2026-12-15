package fr.avenirsesr.portfolio.statistics.indicator.infrastructure.adapter.service;

import fr.avenirsesr.portfolio.common.security.infrastructure.adapter.model.AvenirsSecurityHeaders;
import fr.avenirsesr.portfolio.statistics.indicator.domain.port.input.IndicatorService;
import fr.avenirsesr.portfolio.statistics.indicator.domain.port.output.ActivatedAccountProvider;
import fr.avenirsesr.portfolio.statistics.indicator.domain.port.output.repository.IndicatorRepository;
import fr.avenirsesr.portfolio.statistics.indicator.domain.service.IndicatorServiceImpl;
import fr.avenirsesr.portfolio.statistics.indicator.infrastructure.adapter.client.BackOfficeActivatedAccountProvider;
import java.time.Clock;
import java.time.Duration;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class IndicatorServiceConfig {
  private static final String ADMIN_TOKEN_HEADER = "X-ADMIN-TOKEN";

  @Bean
  public ActivatedAccountProvider activatedAccountProvider(
      @Value("${avenirs.back-office.url:}") String baseUrl,
      @Value("${avenirs.back-office.api-key:}") String apiKey,
      @Value("${avenirs.back-office.timeout:2s}") Duration timeout) {
    if (baseUrl.isBlank()) {
      return filter -> Optional.empty();
    }
    WebClient backOfficeWebClient =
        WebClient.builder()
            .baseUrl(baseUrl)
            .defaultHeader(AvenirsSecurityHeaders.API_KEY, apiKey)
            .filter(forwardAdminToken())
            .build();
    return new BackOfficeActivatedAccountProvider(backOfficeWebClient, timeout);
  }

  private static ExchangeFilterFunction forwardAdminToken() {
    return (request, next) -> {
      String token =
          RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs
              ? attrs.getRequest().getHeader(ADMIN_TOKEN_HEADER)
              : null;
      return next.exchange(
          token == null
              ? request
              : ClientRequest.from(request).header(ADMIN_TOKEN_HEADER, token).build());
    };
  }

  @Bean
  public IndicatorService indicatorService(
      IndicatorRepository indicatorRepository, ActivatedAccountProvider activatedAccountProvider) {
    return new TransactionalIndicatorService(
        new IndicatorServiceImpl(indicatorRepository, activatedAccountProvider, Clock.systemUTC()));
  }
}
