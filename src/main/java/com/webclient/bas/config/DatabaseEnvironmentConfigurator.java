package com.webclient.bas.config;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Configura la fuente de datos antes de iniciar Spring Boot para soportar
 * URLs de Render (DATABASE_URL / SPRING_DATASOURCE_URL en formato postgres://)
 * y activar H2 en memoria cuando Render arranca sin base de datos externa.
 */
public final class DatabaseEnvironmentConfigurator {

    static final String H2_RENDER_URL =
            "jdbc:h2:mem:security_db;DB_CLOSE_DELAY=-1;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE";

    private DatabaseEnvironmentConfigurator() {
    }

    public static void configure() {
        configure(System.getenv(), System::setProperty);
    }

    static void configure(Map<String, String> env, BiConsumer<String, String> propertySetter) {
        String springDatasourceUrl = trimToNull(env.get("SPRING_DATASOURCE_URL"));
        String databaseUrl = trimToNull(env.get("DATABASE_URL"));
        String existingUser = trimToNull(env.get("SPRING_DATASOURCE_USERNAME"));
        String existingPassword = trimToNull(env.get("SPRING_DATASOURCE_PASSWORD"));

        if (springDatasourceUrl != null) {
            if (isPostgresScheme(springDatasourceUrl)) {
                applyPostgresUri(springDatasourceUrl, existingUser, existingPassword, propertySetter);
            }
            return;
        }

        if (databaseUrl != null) {
            if (databaseUrl.startsWith("jdbc:")) {
                propertySetter.accept("spring.datasource.url", databaseUrl);
                return;
            }
            if (isPostgresScheme(databaseUrl)) {
                applyPostgresUri(databaseUrl, existingUser, existingPassword, propertySetter);
                return;
            }
        }

        if (isRenderEnvironment(env)) {
            propertySetter.accept("spring.datasource.url", H2_RENDER_URL);
            propertySetter.accept("spring.datasource.driver-class-name", "org.h2.Driver");
            propertySetter.accept("spring.datasource.username", "sa");
            propertySetter.accept("spring.datasource.password", "");
            System.out.println(
                    "INFO: Ejecutando en Render sin DATABASE_URL ni SPRING_DATASOURCE_URL configurados; "
                            + "se activo H2 en memoria como respaldo. Configura DATABASE_URL o SPRING_DATASOURCE_URL "
                            + "para usar PostgreSQL o MySQL automaticamente."
            );
        }
    }

    private static boolean isRenderEnvironment(Map<String, String> env) {
        return "true".equalsIgnoreCase(trimToNull(env.get("RENDER")))
                || trimToNull(env.get("RENDER_SERVICE_ID")) != null;
    }

    private static boolean isPostgresScheme(String url) {
        return url.startsWith("postgres://") || url.startsWith("postgresql://");
    }

    private static void applyPostgresUri(
            String rawUrl,
            String existingUser,
            String existingPassword,
            BiConsumer<String, String> propertySetter
    ) {
        URI uri = URI.create(rawUrl);
        StringBuilder jdbcUrl = new StringBuilder("jdbc:postgresql://");
        jdbcUrl.append(uri.getHost());
        if (uri.getPort() != -1) {
            jdbcUrl.append(":").append(uri.getPort());
        }
        if (uri.getRawPath() != null) {
            jdbcUrl.append(uri.getRawPath());
        }
        if (uri.getRawQuery() != null && !uri.getRawQuery().isEmpty()) {
            jdbcUrl.append("?").append(uri.getRawQuery());
        }

        propertySetter.accept("spring.datasource.url", jdbcUrl.toString());

        String rawUserInfo = uri.getRawUserInfo();
        if (rawUserInfo != null && !rawUserInfo.isEmpty()) {
            int colonIndex = rawUserInfo.indexOf(':');
            String rawUser = colonIndex >= 0 ? rawUserInfo.substring(0, colonIndex) : rawUserInfo;
            String rawPass = colonIndex >= 0 ? rawUserInfo.substring(colonIndex + 1) : "";

            if (existingUser == null && !rawUser.isEmpty()) {
                propertySetter.accept("spring.datasource.username", urlDecode(rawUser));
            }
            if (existingPassword == null) {
                propertySetter.accept("spring.datasource.password", urlDecode(rawPass));
            }
        }
    }

    private static String urlDecode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
