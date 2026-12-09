package com.webclient.bas.config;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseEnvironmentConfiguratorTest {

    @Test
    void convertsRenderDatabaseUrlWithoutPortToJdbcPostgres() {
        Map<String, String> env = Map.of(
                "RENDER", "true",
                "DATABASE_URL", "postgres://dbuser:secret123@dpg-12345.oregon-postgres.render.com/security_db"
        );
        Map<String, String> props = new LinkedHashMap<>();

        DatabaseEnvironmentConfigurator.configure(env, props::put);

        assertEquals(
                "jdbc:postgresql://dpg-12345.oregon-postgres.render.com/security_db",
                props.get("spring.datasource.url")
        );
        assertEquals("dbuser", props.get("spring.datasource.username"));
        assertEquals("secret123", props.get("spring.datasource.password"));
    }

    @Test
    void convertsSpringDatasourceUrlWithEncodedPasswordAndQueryParams() {
        Map<String, String> env = Map.of(
                "SPRING_DATASOURCE_URL", "postgresql://admin:p%3Ass%21@db.example.com:5432/appdb?sslmode=require"
        );
        Map<String, String> props = new LinkedHashMap<>();

        DatabaseEnvironmentConfigurator.configure(env, props::put);

        assertEquals(
                "jdbc:postgresql://db.example.com:5432/appdb?sslmode=require",
                props.get("spring.datasource.url")
        );
        assertEquals("admin", props.get("spring.datasource.username"));
        assertEquals("p:ss!", props.get("spring.datasource.password"));
    }

    @Test
    void activatesInMemoryH2OnRenderWhenNoDatabaseEnvIsConfigured() {
        Map<String, String> env = Map.of("RENDER", "true");
        Map<String, String> props = new LinkedHashMap<>();

        DatabaseEnvironmentConfigurator.configure(env, props::put);

        assertEquals(DatabaseEnvironmentConfigurator.H2_RENDER_URL, props.get("spring.datasource.url"));
        assertEquals("org.h2.Driver", props.get("spring.datasource.driver-class-name"));
        assertEquals("sa", props.get("spring.datasource.username"));
        assertEquals("", props.get("spring.datasource.password"));
    }

    @Test
    void leavesLocalDefaultsUntouchedWhenNotOnRenderAndNoEnvSet() {
        Map<String, String> props = new LinkedHashMap<>();

        DatabaseEnvironmentConfigurator.configure(Map.of(), props::put);

        assertTrue(props.isEmpty());
    }
}
