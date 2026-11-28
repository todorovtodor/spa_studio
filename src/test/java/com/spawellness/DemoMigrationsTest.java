package com.spawellness;

import com.spawellness.service.MailService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Starting the context runs every Flyway migration on an empty PostgreSQL and then lets Hibernate
 * validate the result against the entities, so a schema/entity mismatch fails here.
 */
@SpringBootTest
@ActiveProfiles("demo")
class DemoMigrationsTest extends PostgresTest {

    @Autowired JdbcTemplate jdbc;
    @MockitoBean MailService mailService;

    @Test
    void schemaMatchesEntitiesAndDemoDataIsLoaded() {
        assertTrue(count("select count(*) from users where role = 'ADMIN'") >= 1);
        assertTrue(count("select count(*) from specialist") >= 4);
        assertTrue(count("select count(*) from treatment") >= 6);
        assertTrue(count("select count(*) from schedule") > 0);
    }

    @Test
    void documentedDemoPasswordsMatchTheSeededHashes() {
        var encoder = new BCryptPasswordEncoder();
        assertTrue(encoder.matches("Admin123!", hashOf("admin@spaservices.bg")));
        assertTrue(encoder.matches("Spa12345!", hashOf("stefan.massage@spaservices.bg")));
        assertTrue(encoder.matches("Spa12345!", hashOf("reception.aqua@spaservices.bg")));
    }

    private String hashOf(String email) {
        return jdbc.queryForObject("select password from users where email = ?", String.class, email);
    }

    private int count(String sql) {
        return jdbc.queryForObject(sql, Integer.class);
    }
}
