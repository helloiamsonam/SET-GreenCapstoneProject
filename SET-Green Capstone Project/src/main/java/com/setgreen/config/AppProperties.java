package com.setgreen.config;

import java.time.Duration;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Application settings, bound from the {@code app.*} properties (usually set through environment variables).
 *
 * @param frontendUrl base URL of the React app, used in links sent by email
 * @param mailFrom    sender address of outgoing email
 * @param jwt         token settings
 * @param cors        allowed browser origins
 * @param bootstrap   data created on startup
 */
@ConfigurationProperties(prefix = "app")
public record AppProperties(
        @DefaultValue("http://localhost:5173/") String frontendUrl,
        @DefaultValue("no-reply@localhost") String mailFrom,
        Jwt jwt,
        Cors cors,
        Bootstrap bootstrap) {

    /**
     * @param secret     HMAC secret, at least 64 bytes (512 bits) for HS512
     * @param expiration how long a login token stays valid
     */
    public record Jwt(String secret, @DefaultValue("24h") Duration expiration) {
    }

    /** @param allowedOrigins origins allowed to call the API from a browser */
    public record Cors(@DefaultValue("http://localhost:5173") List<String> allowedOrigins) {
    }

    /**
     * @param adminEmail    email of the admin account created on first start (skipped when blank)
     * @param adminPassword password of that admin account (skipped when blank)
     * @param teamFiles     CSV resources to import teams from: school, team, arbiter name, class, gender.
     *                      The district takes its name from the file name.
     */
    public record Bootstrap(String adminEmail, String adminPassword, List<String> teamFiles) {
    }
}
