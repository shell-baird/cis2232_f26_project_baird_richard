package ca.hccis.osrsapplication.config;

import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;

/**
 * Configuration class responsible for managing application
 * security within the OSRS Gold Management application.
 *
 * Configures Spring Security as an OAuth2 resource server
 * using JSON Web Tokens (JWT) for authentication.
 *
 * Only endpoints located under /api/secure/ require
 * authentication. All other application endpoints remain
 * publicly accessible for classroom demonstration purposes.
 *
 * Also defines the bearer authentication scheme used
 * by Swagger to test secured REST endpoints.
 *
 * This configuration is intended for local classroom
 * demonstration and is not designed for production use.
 * @author RB
 * @date 17/12/2026
 */
@Configuration
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class SecurityConfig {

    /**
     * Creates and configures the JWT decoder used to
     * authenticate incoming bearer tokens.
     *
     * The secret key is retrieved from the application's
     * configuration properties rather than being directly
     * defined within this class.
     *
     * Uses the HS256 signing algorithm to verify token
     * signatures and validates the expected token issuer.
     *
     * @param secret the secret key used to verify JWT signatures
     * @return the configured JWT decoder
     */
    @Bean
    JwtDecoder jwtDecoder(
            @Value("${app.jwt.secret}") String secret) {

        // Create the JWT decoder using the configured secret key.
        var decoder = NimbusJwtDecoder.withSecretKey(
                        new SecretKeySpec(
                                secret.getBytes(StandardCharsets.UTF_8),
                                "HmacSHA256"
                        )
                )
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        // Validate the token issuer and standard timestamp claims.
        decoder.setJwtValidator(
                JwtValidators.createDefaultWithIssuer(
                        "osrs-classroom")
        );

        return decoder;
    }

    /**
     * Configures the application's security filter chain.
     *
     * Requests to secured API endpoints require a valid
     * JWT bearer token before access is granted.
     *
     * All remaining endpoints are publicly accessible
     * to support the classroom demonstration.
     *
     * CSRF protection is disabled for this local demonstration.
     *
     * @param http the Spring Security HTTP configuration
     * @return the configured security filter chain
     * @throws Exception if the security configuration fails
     */
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        return http

                // Require authentication for secured API endpoints.
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/api/secure/**")
                        .authenticated()

                        // Allow access to all other endpoints.
                        .anyRequest()
                        .permitAll()
                )

                // Disable CSRF protection for this demonstration.
                .csrf(c -> c.disable())

                // Configure JWT-based resource server authentication.
                .oauth2ResourceServer(o -> o.jwt(j -> {}))

                // Build and return the security configuration.
                .build();
    }
}