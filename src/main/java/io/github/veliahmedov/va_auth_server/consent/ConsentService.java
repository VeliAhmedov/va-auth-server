package io.github.veliahmedov.va_auth_server.consent;

import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsent;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ConsentService {

    public record ScopeView(String scope, String description){}

    public record ConsentView(String clientId, String clientName, String state, String principalName,
                              List<ScopeView> toApprove, List<ScopeView> approved){}

    private static final Map<String, String> DESCRIPTIONS = Map.of(
            OidcScopes.PROFILE, "Your username",
            OidcScopes.EMAIL, "Your email address",
            "api.read", "Read your data through the API",
            "api.write", "Create and change your data through the API");

    private final RegisteredClientRepository clients;
    private final OAuth2AuthorizationConsentService consents;

    public ConsentService(RegisteredClientRepository clients, OAuth2AuthorizationConsentService consents) {
        this.clients = clients;
        this.consents = consents;
    }
    public ConsentView buildView(String clientId, String scope, String state, String principalName) {
        RegisteredClient client = clients.findByClientId(clientId);
        if (client == null) {
            // the authorize endpoint already validated the client, so this is not expected
            throw new IllegalArgumentException("Unknown client");
        }

        OAuth2AuthorizationConsent previous = consents.findById(client.getId(), principalName);
        Set<String> already = previous != null ? previous.getScopes() : Set.of();

        List<ScopeView> toApprove = new ArrayList<>();
        List<ScopeView> approved = new ArrayList<>();
        for (String s : StringUtils.tokenizeToStringArray(scope, " ")) {
            if (OidcScopes.OPENID.equals(s)) continue; // sign-in itself, nothing to explain
            ScopeView view = new ScopeView(s, DESCRIPTIONS.getOrDefault(s, s));
            (already.contains(s) ? approved : toApprove).add(view);
        }
        return new ConsentView(clientId, client.getClientName(), state, principalName, toApprove, approved);
    }
}
