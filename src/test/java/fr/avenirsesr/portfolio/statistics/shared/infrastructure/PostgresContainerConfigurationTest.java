package fr.avenirsesr.portfolio.statistics.shared.infrastructure;

import fr.avenirsesr.portfolio.statistics.shared.config.PostgresContainersConfig;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

@Import(PostgresContainersConfig.class)
@TestPropertySource(
    properties = {
      "spring.datasource.driver-class-name=org.postgresql.Driver",
      "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect",
      "spring.jpa.properties.hibernate.default_schema=public",
      "spring.jpa.properties.hibernate.hbm2ddl.auto=create-drop"
    })
public abstract class PostgresContainerConfigurationTest extends ContainerConfigurationTest {}
