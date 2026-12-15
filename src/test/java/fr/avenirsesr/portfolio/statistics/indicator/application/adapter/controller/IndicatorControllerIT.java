package fr.avenirsesr.portfolio.statistics.indicator.application.adapter.controller;

import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.FEEDBACK_REQUESTED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.FEEDBACK_SUBMITTED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.TRACE_CREATED;
import static fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType.USER_LOGGED_IN;

import fr.avenirsesr.portfolio.common.security.infrastructure.adapter.model.AvenirsSecurityHeaders;
import fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType;
import fr.avenirsesr.portfolio.common.testutils.BddLogger;
import fr.avenirsesr.portfolio.statistics.event.domain.port.output.repository.StatisticEventRepository;
import fr.avenirsesr.portfolio.statistics.event.infrastructure.adapter.repository.StatisticEventJpaRepository;
import fr.avenirsesr.portfolio.statistics.event.infrastructure.fixture.StatisticEventFixture;
import fr.avenirsesr.portfolio.statistics.shared.infrastructure.PostgresContainerConfigurationTest;
import java.time.Instant;
import java.util.UUID;
import java.util.function.Function;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriBuilder;

@Transactional(propagation = Propagation.NOT_SUPPORTED)
class IndicatorControllerIT extends PostgresContainerConfigurationTest {

  private static final String BASE_PATH = "/statistics/indicators";
  private static final String ADMIN_TOKEN_HEADER = "X-ADMIN-TOKEN";
  private static final UUID INSTITUTION_ID = UUID.randomUUID();

  @Autowired private WebTestClient webTestClient;
  @Autowired private StatisticEventRepository statisticEventRepository;
  @Autowired private StatisticEventJpaRepository statisticEventJpaRepository;

  @Value("${admin.token}")
  private String adminToken;

  @Value("${user.super-admin.payload}")
  private String superAdminPayload;

  @Value("${user.super-admin.signature}")
  private String superAdminSignature;

  @Value("${user.staff.payload}")
  private String staffPayload;

  @Value("${user.staff.signature}")
  private String staffSignature;

  @BeforeEach
  void setupGiven() {
    BddLogger.given("two actors who logged in and used the portfolio in january and march");
    statisticEventJpaRepository.deleteAll();
    event("alice", USER_LOGGED_IN, "2026-01-05T08:00:00Z");
    event("alice", TRACE_CREATED, "2026-01-05T09:00:00Z");
    event("alice", FEEDBACK_REQUESTED, "2026-01-06T09:00:00Z");
    event("bob", USER_LOGGED_IN, "2026-03-10T08:00:00Z");
    event("bob", FEEDBACK_SUBMITTED, "2026-03-10T09:00:00Z");
  }

  @Nested
  class WhenTheCallerIsAnAdministrator {

    @Test
    void thenTheActiveUsersShouldBeReturnedWithoutRateWhenTheBackOfficeIsNotConfigured() {
      BddLogger.when("GET /active-users is called");
      var response = get("/active-users", uri -> uri.queryParam("institutionId", INSTITUTION_ID));

      BddLogger.then("the active users are counted and the rate is null");
      response
          .expectStatus()
          .isOk()
          .expectBody()
          .jsonPath("$.activeUsers")
          .isEqualTo(2)
          .jsonPath("$.activatedAccounts")
          .isEmpty()
          .jsonPath("$.activeRate")
          .isEmpty();
    }

    @Test
    void thenTheUsagesShouldBeCounted() {
      BddLogger.when("GET /usages is called");
      var response = get("/usages", uri -> uri);

      BddLogger.then("each usage is counted and the feedback completion computed");
      response
          .expectStatus()
          .isOk()
          .expectBody()
          .jsonPath("$.tracesCreated")
          .isEqualTo(1)
          .jsonPath("$.feedbacksRequested")
          .isEqualTo(1)
          .jsonPath("$.feedbacksSubmitted")
          .isEqualTo(1)
          .jsonPath("$.feedbackCompletionRate")
          .isEqualTo(1.0)
          .jsonPath("$.activitiesPublished")
          .isEqualTo(0);
    }

    @Test
    void thenTheSeriesShouldIncludeThePeriodsWithoutEvent() {
      BddLogger.when("GET /series of the logins is called on the first quarter");
      var response =
          get(
              "/series",
              uri ->
                  uri.queryParam("metric", "LOGINS")
                      .queryParam("granularity", "MONTH")
                      .queryParam("from", "2026-01-01")
                      .queryParam("to", "2026-03-31"));

      BddLogger.then("february is returned with 0");
      response
          .expectStatus()
          .isOk()
          .expectBody()
          .jsonPath("$.length()")
          .isEqualTo(3)
          .jsonPath("$[0].periodStart")
          .isEqualTo("2026-01-01")
          .jsonPath("$[0].count")
          .isEqualTo(1)
          .jsonPath("$[1].count")
          .isEqualTo(0)
          .jsonPath("$[2].count")
          .isEqualTo(1);
    }

    @Test
    void thenAPeriodEndingBeforeItStartsShouldBeRejected() {
      BddLogger.when("GET /engagement is called with to before from");
      var response =
          get(
              "/engagement",
              uri -> uri.queryParam("from", "2026-03-01").queryParam("to", "2026-01-01"));

      BddLogger.then("400 END_DATE_BEFORE_START_DATE is returned");
      response
          .expectStatus()
          .isBadRequest()
          .expectBody()
          .jsonPath("$.code")
          .isEqualTo("END_DATE_BEFORE_START_DATE");
    }
  }

  @Nested
  class WhenTheCallerIsNotAllowed {

    @Test
    void thenAWrongAdminTokenShouldBeRejected() {
      BddLogger.when("GET /usages is called with a wrong admin token");
      var response =
          webTestClient
              .get()
              .uri(BASE_PATH + "/usages")
              .header(AvenirsSecurityHeaders.SIGNED_CONTEXT, superAdminPayload)
              .header(AvenirsSecurityHeaders.CONTEXT_SIGNATURE, superAdminSignature)
              .header(ADMIN_TOKEN_HEADER, "wrong-token")
              .exchange();

      BddLogger.then("403 Forbidden is returned");
      response.expectStatus().isForbidden();
    }

    @Test
    void thenAUserWithoutTheReadAuthorityShouldBeRejected() {
      BddLogger.when("GET /usages is called by a staff member");
      var response =
          webTestClient
              .get()
              .uri(BASE_PATH + "/usages")
              .header(AvenirsSecurityHeaders.SIGNED_CONTEXT, staffPayload)
              .header(AvenirsSecurityHeaders.CONTEXT_SIGNATURE, staffSignature)
              .header(ADMIN_TOKEN_HEADER, adminToken)
              .exchange();

      BddLogger.then("403 Forbidden is returned");
      response.expectStatus().isForbidden();
    }
  }

  private WebTestClient.ResponseSpec get(String path, Function<UriBuilder, UriBuilder> query) {
    return webTestClient
        .get()
        .uri(uri -> query.apply(uri.path(BASE_PATH + path)).build())
        .header(AvenirsSecurityHeaders.SIGNED_CONTEXT, superAdminPayload)
        .header(AvenirsSecurityHeaders.CONTEXT_SIGNATURE, superAdminSignature)
        .header(ADMIN_TOKEN_HEADER, adminToken)
        .exchange();
  }

  private void event(String actorId, EStatisticEventType type, String occurredAt) {
    statisticEventRepository.save(
        StatisticEventFixture.create()
            .withActorId(actorId)
            .withEventType(type)
            .withOccurredAt(Instant.parse(occurredAt))
            .withInstitutionId(INSTITUTION_ID)
            .toModel());
  }
}
