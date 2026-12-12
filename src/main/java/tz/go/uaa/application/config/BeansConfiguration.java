package tz.go.uaa.application.config;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.cfg.EnumFeature;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestTemplate;

import javax.sql.DataSource;

@Configuration
public class BeansConfiguration {

    private final DataSource dataSource;

    public BeansConfiguration(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Bean
    JdbcTemplate jdbcTemplate() {
        return new JdbcTemplate(dataSource);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(30000); // Enforce 30 seconds timeoutConnectTimeout(30000);
        return new RestTemplate(factory);
    }

    // Jackson 3 mappers are immutable; customize the auto-configured JsonMapper via a builder.
    // java.time (Instant, LocalDate, ...) support is built in and auto-registered in Jackson 3.
    @Bean
    JsonMapperBuilderCustomizer jacksonCustomizer() {
        return builder -> builder
                // ISO-8601 dates instead of numeric timestamps
                .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
                // Faster enum handling (VERY helpful when tokens contain roles/scopes)
                .enable(EnumFeature.WRITE_ENUMS_USING_TO_STRING)
                .enable(EnumFeature.READ_ENUMS_USING_TO_STRING)
                // DO NOT FAIL on unknown fields (microservices evolve)
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

}
