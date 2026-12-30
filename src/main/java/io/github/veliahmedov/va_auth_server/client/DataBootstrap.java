package io.github.veliahmedov.va_auth_server.client;

import io.github.veliahmedov.va_auth_server.user.UserEntity;
import io.github.veliahmedov.va_auth_server.user.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Set;
import java.util.UUID;
// after  app started, automatically populate db with initial test users and oauth2 clients
// as stated it put mock values for development that is why dev Profile active
@Profile("dev")
@Component
public class DataBootstrap implements ApplicationRunner {
    // to find and save oauth2 clients (to request access to resource on behalf of user)
    private final RegisteredClientRepository clients;
    // to find and save users
    private final UserRepository users;
    // hash password and client secrets
    private final PasswordEncoder encoder;

    @Value("${app.bootstrap.demo-user-password}")
    private String demoUserPassword;

    @Value("${app.bootstrap.demo-client-secret}")
    private String demoClientSecret;

    @Value("${app.bootstrap.demo-service-secret}")
    private String demoServiceSecret;

    public DataBootstrap(RegisteredClientRepository clients, UserRepository users, PasswordEncoder encoder) {
        this.clients = clients;
        this.users = users;
        this.encoder = encoder;
    }
    // TODO: will be replaced in the future

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        // create default user if not created (placeholder)
        if (!users.existsByUsername("user")) {
            UserEntity u = new UserEntity();
            u.setUsername("user");
            u.setEmail("user@example.com");
            u.setPasswordHash(encoder.encode(demoUserPassword));
            u.setRoles(Set.of("USER"));
            users.save(u);
        }
        // id -> Primary key used by auth server
        // clientId -> public identifier that app use during oauth2 requests
        if (clients.findByClientId("demo-client") == null) {
            clients.save(RegisteredClient.withId(UUID.randomUUID().toString())
                    //client identity
                    .clientId("demo-client")
                    .clientName("Demo Client")
                    .clientSecret(encoder.encode(demoClientSecret))
                    // client auth using HTTP basic auth
                    .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                    // 1. app auth client and client exchange auth code for tokens, 2. refresh for access token
                    .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                    .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                    .redirectUri("http://127.0.0.1:8086/login/oauth2/code/demo-client")
                    .scope(OidcScopes.OPENID) // enable OIDC user auth and an ID token.
                    .scope(OidcScopes.PROFILE) // request profile claims like  username
                    .scope(OidcScopes.EMAIL) // request mail claims
                    .scope("api.read") // request permission to read API
                    .scope("api.write") // request permission to modify API
                    .clientSettings(ClientSettings.builder()
                            .requireAuthorizationConsent(true).requireProofKey(true).build())
                            .tokenSettings(tokenSettings())
                    .build());
        }
        //public client
        if (clients.findByClientId("demo-spa") == null) {
            clients.save(RegisteredClient.withId(UUID.randomUUID().toString())
                    .clientId("demo-spa")
                    .clientName("Demo SPA (public)")
                    .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                    .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                    .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                    .redirectUri("http://127.0.0.1:5173/callback")
                    //unlike demo-client, it doesn't have permission for modification
                    .scope(OidcScopes.OPENID)
                    .scope(OidcScopes.PROFILE)
                    .scope(OidcScopes.EMAIL)
                    .scope("api.read")
                    .clientSettings(ClientSettings.builder()
                            .requireAuthorizationConsent(true).requireProofKey(true).build())
                    .tokenSettings(TokenSettings.builder()
                            .reuseRefreshTokens(false)
                            .build())
                    .build());
        }
        // third client for machine to machine call testing
        if (clients.findByClientId("demo-service") == null) {
            clients.save(RegisteredClient.withId(UUID.randomUUID().toString())
                    .clientId("demo-service")
                    .clientName("Demo Service (client credentials)")
                    .clientSecret(encoder.encode(demoServiceSecret))
                    .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                    .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                    .scope("api.read")
                    .tokenSettings(tokenSettings())
                    .build());
        }
    }
    private static TokenSettings tokenSettings() {
        return TokenSettings.builder()
                .accessTokenTimeToLive(Duration.ofMinutes(10))
                .refreshTokenTimeToLive(Duration.ofHours(4))
                .reuseRefreshTokens(false)   // every refresh token gives new refresh token to use
                .build();
    }
}
// depending on request from auth server or authorization, it can send different user info