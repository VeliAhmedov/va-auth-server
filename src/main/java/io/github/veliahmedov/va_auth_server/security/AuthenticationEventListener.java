package io.github.veliahmedov.va_auth_server.security;

import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

@Component
public class AuthenticationEventListener {
    private final LoginAttemptService loginAttemptService;

    public AuthenticationEventListener(LoginAttemptService loginAttemptService) {
        this.loginAttemptService = loginAttemptService;
    }

    // event when failed auth caused by incorrect credentials, for it to publish as an event in the future
    @EventListener
    public void onAuthFailure(AuthenticationFailureBadCredentialsEvent event) {
        // in case of auth event was not triggered by credentials login, this is done as spring globally auth
        // (not only credentials, as app support multiple way to login, like credentials, 3rd party or API request with JWT)
        // this is done for to send event only credentials one not 3rd party or API request with JWT bearer
        if (!(event.getAuthentication() instanceof UsernamePasswordAuthenticationToken)) {
            return;
        }

        String username = event.getAuthentication().getName();
        loginAttemptService.loginAttemptFailed(username);
    }
    // after successful authentication
    @EventListener
    public void onAuthSuccess(AuthenticationSuccessEvent event) {
        if (!(event.getAuthentication() instanceof UsernamePasswordAuthenticationToken)) {
            return;
        }
        String username = event.getAuthentication().getName();
        loginAttemptService.loginAttemptSuccess(username);
    }
}
// overall flow of bad credentials:
/*
1. user submit incorrect credentials
2. spring sec load user through CustomUserDetailsService
3. spring sec verify then reject
4. it publishes AuthenticationFailureBadCredentialsEvent (thrown out alongside result)
5. AuthenticationEventListener receives it (when we look up if it has name of us)
6. LoginAttemptService.loginFailed() executes
7. PostgreSQL increments failed_attempts to 1
8. same does happen until 5
9. after fifth (failed_attempts = 5), PostgreSQL set "locked_until = CURRENT_TIMESTAMP + INTERVAL '15 minutes'"
10. when you try 6th time, CustomUserDetailsService checks "boolean locked = userEntity.getLockedUntil() != null && userEntity.getLockedUntil().isAfter(Instant.now());"
11. then .accountLocked(locked), spring reject auth because it is locked
12. after 15 minutes, count revert to 0 and account no longer locked
 */
