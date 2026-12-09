package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.controller;

import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto.ActiveUsersDTO;
import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto.EngagementDTO;
import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto.GroupCountDTO;
import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto.LoginsDTO;
import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto.PeriodCountDTO;
import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto.RetentionCohortDTO;
import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.dto.UsagesDTO;
import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.mapper.ActiveUsersDtoMapper;
import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.mapper.EngagementDtoMapper;
import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.mapper.GroupCountDtoMapper;
import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.mapper.LoginsDtoMapper;
import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.mapper.PeriodCountDtoMapper;
import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.mapper.RetentionCohortDtoMapper;
import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.mapper.UsagesDtoMapper;
import fr.avenirsesr.portfolio.statistics.indicator.application.adapter.request.IndicatorFilterRequest;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EGranularity;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EGroupBy;
import fr.avenirsesr.portfolio.statistics.indicator.domain.model.enums.EIndicator;
import fr.avenirsesr.portfolio.statistics.indicator.domain.port.input.IndicatorService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/statistics/indicators")
public class IndicatorController {

  private final IndicatorService indicatorService;

  @Value("${admin.token:}")
  private String adminToken;

  @PreAuthorize("hasAuthority('statistic-event:read')")
  @GetMapping("/active-users")
  public ResponseEntity<ActiveUsersDTO> getActiveUsers(
      @ParameterObject IndicatorFilterRequest filter,
      @RequestHeader(name = "X-ADMIN-TOKEN") String token) {
    log.debug("Received request to get the active users indicator {}", filter);
    return respond(
        token,
        () -> ActiveUsersDtoMapper.INSTANCE.toDTO(indicatorService.activeUsers(filter.toDomain())));
  }

  @PreAuthorize("hasAuthority('statistic-event:read')")
  @GetMapping("/logins")
  public ResponseEntity<LoginsDTO> getLogins(
      @ParameterObject IndicatorFilterRequest filter,
      @RequestHeader(name = "X-ADMIN-TOKEN") String token) {
    log.debug("Received request to get the logins indicator {}", filter);
    return respond(
        token, () -> LoginsDtoMapper.INSTANCE.toDTO(indicatorService.logins(filter.toDomain())));
  }

  @PreAuthorize("hasAuthority('statistic-event:read')")
  @GetMapping("/engagement")
  public ResponseEntity<EngagementDTO> getEngagement(
      @ParameterObject IndicatorFilterRequest filter,
      @RequestHeader(name = "X-ADMIN-TOKEN") String token) {
    log.debug("Received request to get the engagement indicator {}", filter);
    return respond(
        token,
        () -> EngagementDtoMapper.INSTANCE.toDTO(indicatorService.engagement(filter.toDomain())));
  }

  @PreAuthorize("hasAuthority('statistic-event:read')")
  @GetMapping("/retention")
  public ResponseEntity<List<RetentionCohortDTO>> getRetention(
      @ParameterObject IndicatorFilterRequest filter,
      @Parameter(
              in = ParameterIn.QUERY,
              schema = @Schema(ref = "#/components/schemas/EGranularity"))
          @RequestParam(defaultValue = "MONTH")
          EGranularity granularity,
      @RequestParam(defaultValue = "3") int periods,
      @RequestHeader(name = "X-ADMIN-TOKEN") String token) {
    log.debug(
        "Received request to get the retention indicator {} (granularity={}, periods={})",
        filter,
        granularity,
        periods);
    return respond(
        token,
        () ->
            indicatorService.retention(filter.toDomain(), granularity, periods).stream()
                .map(RetentionCohortDtoMapper.INSTANCE::toDTO)
                .toList());
  }

  @PreAuthorize("hasAuthority('statistic-event:read')")
  @GetMapping("/usages")
  public ResponseEntity<UsagesDTO> getUsages(
      @ParameterObject IndicatorFilterRequest filter,
      @RequestHeader(name = "X-ADMIN-TOKEN") String token) {
    log.debug("Received request to get the usages indicator {}", filter);
    return respond(
        token, () -> UsagesDtoMapper.INSTANCE.toDTO(indicatorService.usages(filter.toDomain())));
  }

  @PreAuthorize("hasAuthority('statistic-event:read')")
  @GetMapping("/breakdown")
  public ResponseEntity<List<GroupCountDTO>> getBreakdown(
      @ParameterObject IndicatorFilterRequest filter,
      @Parameter(in = ParameterIn.QUERY, schema = @Schema(ref = "#/components/schemas/EIndicator"))
          @RequestParam
          EIndicator indicator,
      @Parameter(in = ParameterIn.QUERY, schema = @Schema(ref = "#/components/schemas/EGroupBy"))
          @RequestParam
          EGroupBy groupBy,
      @RequestHeader(name = "X-ADMIN-TOKEN") String token) {
    log.debug(
        "Received request to get the breakdown of [{}] by [{}] {}", indicator, groupBy, filter);
    return respond(
        token,
        () ->
            indicatorService.breakdown(filter.toDomain(), indicator, groupBy).stream()
                .map(GroupCountDtoMapper.INSTANCE::toDTO)
                .toList());
  }

  @PreAuthorize("hasAuthority('statistic-event:read')")
  @GetMapping("/series")
  public ResponseEntity<List<PeriodCountDTO>> getSeries(
      @ParameterObject IndicatorFilterRequest filter,
      @Parameter(in = ParameterIn.QUERY, schema = @Schema(ref = "#/components/schemas/EIndicator"))
          @RequestParam
          EIndicator indicator,
      @Parameter(
              in = ParameterIn.QUERY,
              schema = @Schema(ref = "#/components/schemas/EGranularity"))
          @RequestParam(defaultValue = "MONTH")
          EGranularity granularity,
      @RequestHeader(name = "X-ADMIN-TOKEN") String token) {
    log.debug(
        "Received request to get the series of [{}] by [{}] {}", indicator, granularity, filter);
    return respond(
        token,
        () ->
            indicatorService.series(filter.toDomain(), indicator, granularity).stream()
                .map(PeriodCountDtoMapper.INSTANCE::toDTO)
                .toList());
  }

  private <T> ResponseEntity<T> respond(String token, Supplier<T> indicator) {
    HttpStatus rejection = checkAdminToken(token);
    if (rejection != null) {
      return ResponseEntity.status(rejection).build();
    }
    return ResponseEntity.ok(indicator.get());
  }

  private HttpStatus checkAdminToken(String token) {
    if (adminToken == null || adminToken.isBlank()) {
      return HttpStatus.SERVICE_UNAVAILABLE;
    }
    if (!adminToken.equals(token)) {
      return HttpStatus.FORBIDDEN;
    }
    return null;
  }
}
