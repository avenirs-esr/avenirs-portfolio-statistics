package fr.avenirsesr.portfolio.statistics.indicator.infrastructure.adapter.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.IndicatorFilter;
import fr.avenirsesr.portfolio.statistics.indicator.domain.port.output.ActivatedAccountProvider;
import java.time.Duration;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;

@Slf4j
@RequiredArgsConstructor
public class BackOfficeActivatedAccountProvider implements ActivatedAccountProvider {

  private static final String ACCOUNTS_PATH = "/back-office/admin/statistics/accounts";

  private final WebClient webClient;
  private final Duration timeout;

  @Override
  public Optional<Long> countActivatedAccounts(IndicatorFilter filter) {
    try {
      return Optional.ofNullable(
              webClient
                  .get()
                  .uri(
                      uri ->
                          uri.path(ACCOUNTS_PATH)
                              .queryParamIfPresent(
                                  "institutionId", Optional.ofNullable(filter.institutionId()))
                              .queryParamIfPresent(
                                  "programId", Optional.ofNullable(filter.programId()))
                              .queryParamIfPresent(
                                  "category", Optional.ofNullable(filter.actorCategory()))
                              .queryParamIfPresent("to", Optional.ofNullable(filter.to()))
                              .build())
                  .retrieve()
                  .bodyToMono(AccountIndicatorsResponse.class)
                  .block(timeout))
          .map(AccountIndicatorsResponse::activated);
    } catch (WebClientException | IllegalStateException e) {
      log.warn(
          "Activated accounts not read from the back-office: {} {}",
          e.getClass().getSimpleName(),
          e.getMessage());
      return Optional.empty();
    }
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  record AccountIndicatorsResponse(Long activated) {}
}
