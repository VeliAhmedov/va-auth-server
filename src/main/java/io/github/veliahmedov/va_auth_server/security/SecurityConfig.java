package io.github.veliahmedov.va_auth_server.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;

@Configuration
public class SecurityConfig {
    // chain 1: activated on OAuth2/OIDC endpoints (/oauth2/ ; /userinfo ; /.well-known/)
    @Bean
    @Order(1)
    SecurityFilterChain authServerChain(HttpSecurity http) throws Exception {
        http.oauth2AuthorizationServer(os -> {
            http.securityMatcher(os.getEndpointsMatcher());
            os.oidc(Customizer.withDefaults());
            os.authorizationEndpoint(e -> e.consentPage("/oauth2/consent"));
        });
        http.authorizeHttpRequests(a -> a.anyRequest().authenticated())
                .oauth2ResourceServer(rs -> rs.jwt(Customizer.withDefaults())) // needed for /userinfo
                .exceptionHandling(e -> e.defaultAuthenticationEntryPointFor(
                        new LoginUrlAuthenticationEntryPoint("/login"),
                        new MediaTypeRequestMatcher(MediaType.TEXT_HTML)));
        return http.build();
    }
    //Chain 2: default for everthing else (pages, login form
    @Bean
    @Order(2)
    SecurityFilterChain defaultChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(a -> a
                .requestMatchers("/", "/login", "/register", "/error", "/css/**").permitAll()
                .requestMatchers("/actuator/health").permitAll()
                .anyRequest().authenticated())
                .formLogin( f -> f.loginPage("/login"));
        return http.build();
    }
}
