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
// how event listener works
/*
1. User submit login credentials
2. spring sec auth user
3. spring sec auth event
4. in AuthenticationEventListener, Spring automatically invoke matching @EventListener method (again abstraction and spring magic)
5. LoginAttemptService / AuditService process done through PostgreSQL
NOTE: in scenario, it would make sense to inject listener to controller but spring itself automatically picks up events and publishes which make things easier
 */
