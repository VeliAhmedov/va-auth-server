package io.github.veliahmedov.va_auth_server.config;

import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.client.JdbcRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;

// where and how OAUTH 2 tokens and session state will be stored (currently it is stored in PostgreSQL)
@Configuration
public class OAuthStorageConfig {
    // handle, registered oauth2 clients
    // stored in "oauth2_registered_client" column
    @Bean
    RegisteredClientRepository registeredClientRepository(JdbcTemplate jdbcTemplate) {
        return new JdbcRegisteredClientRepository(jdbcTemplate);
    }
    // persist oauth2 auth records (auth code, access and refresh token, token expire, auth scopes, associated user and clients)
    // stored in "oauth2_authorization" column
    @Bean
    OAuth2AuthorizationService oAuth2AuthorizationService(JdbcTemplate jdbcTemplate, RegisteredClientRepository repo) {
        return new JdbcOAuth2AuthorizationService(jdbcTemplate, repo);
    }
    // to store user consent decisions (client auths to access their profile)
    // store relationship between registered client, user, and approved auth/scope
    // stored in "oauth2_authorization_consent" column
    @Bean
    OAuth2AuthorizationConsentService oAuth2AuthorizationConsentService(JdbcTemplate jdbcTemplate, RegisteredClientRepository repo) {
        return new JdbcOAuth2AuthorizationConsentService(jdbcTemplate, repo);
    }

}
