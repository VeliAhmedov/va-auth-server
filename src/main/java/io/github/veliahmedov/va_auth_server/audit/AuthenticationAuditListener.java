package io.github.veliahmedov.va_auth_server.audit;

import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.event.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;

// @EventListener tell spring method listens for specific event of event type (AuthenticationSuccessEvent) triggered
// when spring publish event, it automatically invokes this  method and provide event object
// in which "event.getAuthentication().getName()" get username of user from event object
// and "auditService.record(username, "LOGIN_SUCCESS");" do operation with event object, in our case i save to DB for report audit
@Component
public class AuthenticationAuditListener {
    private final AuditService auditService;
    public AuthenticationAuditListener(AuditService auditService) {
        this.auditService = auditService;
    }

    // Listeners are ones catching events that published by Spring. inside method listener handles event
    @EventListener
    public void onLoginSuccess(AuthenticationSuccessEvent event) {
        checkAndLog(event, AuditEventType.LOGIN_SUCCESS);
    }

    @EventListener
    public void onLoginFailure(AuthenticationFailureBadCredentialsEvent event){
        checkAndLog(event, AuditEventType.LOGIN_FAILURE);
    }

    @EventListener
    public void onLoginLocked(AuthenticationFailureLockedEvent event){
        checkAndLog(event, AuditEventType.LOGIN_LOCKED);
    }

    @EventListener
    public void onLoginDisabled(AuthenticationFailureDisabledEvent event){
        checkAndLog(event, AuditEventType.LOGIN_DISABLED);
    }

    private void checkAndLog(AbstractAuthenticationEvent event, AuditEventType eventType) {
        Authentication auth = event.getAuthentication();
        if (!(auth instanceof UsernamePasswordAuthenticationToken)) {
            return;
        }
        auditService.record(auth.getName(), eventType, ipAddress(auth));
    }

    private String ipAddress(Authentication auth) {
        return auth.getDetails() instanceof WebAuthenticationDetails w ? w.getRemoteAddress() : null;
    }
}
