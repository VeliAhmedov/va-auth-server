package io.github.veliahmedov.va_auth_server.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;

@Configuration
public class SecurityConfig {
    // chain 1: activated on OAuth2/OIDC endpoints (/oauth2/ ; /userinfo ; /.well-known/)
    @Bean
    @Order(1)   //first this
    SecurityFilterChain authServerChain(HttpSecurity http, JwtDecoder jwtDecoder) throws Exception {
        // configure auth server endpoints
        http.oauth2AuthorizationServer(os -> {
            http.securityMatcher(os.getEndpointsMatcher());   // identify requests
            os.oidc(Customizer.withDefaults());               // enable OIDC features
            // use custom consent page instead of default one
            os.authorizationEndpoint(e -> e.consentPage("/oauth2/consent"));
        });
        // require auth for every HTTP requests handled by this chain
        http.authorizeHttpRequests(a -> a.anyRequest().authenticated())
                // configure jwt bearer token auth for protected endpoints like /userinfo
                .oauth2ResourceServer(rs -> rs.jwt(jwt -> jwt.decoder(jwtDecoder)))
                // if user request unauthed protected page, redirect to /login, if it is API/non-HTML show error page
                .exceptionHandling(e -> e.defaultAuthenticationEntryPointFor(
                        new LoginUrlAuthenticationEntryPoint("/login"),
                        new MediaTypeRequestMatcher(MediaType.TEXT_HTML)));
        return http.build();
    }
    //Chain 2: default, ordinary browser pages (pages, login form)
    @Bean
    @Order(2)
    SecurityFilterChain defaultChain(HttpSecurity http) throws Exception {
        // these URLs below are permitted without logged in
        http.authorizeHttpRequests(a -> a
                .requestMatchers("/", "/login", "/register", "/error", "/css/**").permitAll()
                .requestMatchers("/actuator/health").permitAll()
                .anyRequest().authenticated())                     //everything else require login (/login)
                .formLogin( f -> f.loginPage("/login"));  // use custom login page insteadof default
        return http.build();
    }
}
