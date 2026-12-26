package io.github.veliahmedov.va_auth_server.audit;

import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationFailureDisabledEvent;
import org.springframework.security.authentication.event.AuthenticationFailureLockedEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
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
        if (!(event.getAuthentication() instanceof UsernamePasswordAuthenticationToken)) {
            return;
        }
        auditService.record(event.getAuthentication().getName(), AuditEventType.LOGIN_SUCCESS.name());
    }

    @EventListener
    public void onLoginFailure(AuthenticationFailureBadCredentialsEvent event){
        if (!(event.getAuthentication() instanceof UsernamePasswordAuthenticationToken)) {
            return;
        }
        // TODO: CHANGE IN AUDIT ENTITY TO ENUM INSTEAD OF STRING
        auditService.record(event.getAuthentication().getName(), AuditEventType.LOGIN_FAILURE.name());
    }

    public void onLoginLocked(AuthenticationFailureLockedEvent event){
        if (!(event.getAuthentication() instanceof UsernamePasswordAuthenticationToken)) {
            return;
        }
        auditService.record(event.getAuthentication().getName(), AuditEventType.LOGIN_LOCKED.name());
    }

    public void onLoginDisabled(AuthenticationFailureDisabledEvent event){
        if (!(event.getAuthentication() instanceof UsernamePasswordAuthenticationToken)) {
            return;
        }
        auditService.record(event.getAuthentication().getName(), AuditEventType.LOGIN_DISABLED.name());
    }
}
