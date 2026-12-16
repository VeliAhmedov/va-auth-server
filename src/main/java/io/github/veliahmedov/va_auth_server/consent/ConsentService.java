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
// it is data preparation service that gathers client details -> check past user approvals -> package all into ConsentView for HTML consent page
@Service
public class ConsentService {
    // represent one permission (api.read → Read your data through the API)
    public record ScopeView(String scope, String description){}
    // complete info Thymeleaf consent page needs, who is asking (clientName), who is logged in (principalName), security track token (state)
    public record ConsentView(String clientId, String clientName, String state, String principalName,
                              List<ScopeView> toApprove, List<ScopeView> approved){}

    private static final Map<String, String> DESCRIPTIONS = Map.of(
            OidcScopes.PROFILE, "Your username",
            OidcScopes.EMAIL, "Your email address",
            "api.read", "Read your data through the API",
            "api.write", "Create and change your data through the API");

    // to see app's display name via clientId
    private final RegisteredClientRepository clients;
    // for if user has already approved scope for this app in the past, to not ask again
    private final OAuth2AuthorizationConsentService consents;

    public ConsentService(RegisteredClientRepository clients, OAuth2AuthorizationConsentService consents) {
        this.clients = clients;
        this.consents = consents;
    }
    // for /oauth2/consent
    public ConsentView buildView(String clientId, String scope, String state, String principalName) {
        // clientId is app requesting permission like demo-client (not to be confused with resource server client use)
        RegisteredClient client = clients.findByClientId(clientId);
        if (client == null) {
            // the authorize endpoint already validated the client, so this is not expected
            throw new IllegalArgumentException("Unknown client");
        }
        // check past consents, if user contented in the past, it doesn't need to be asked again (fo
        OAuth2AuthorizationConsent previous = consents.findById(client.getId(), principalName);
        // if there is no saved consent, start with empty one
        Set<String> already = previous != null ? previous.getScopes() : Set.of();

        List<ScopeView> toApprove = new ArrayList<>();    // newly requested permission
        List<ScopeView> approved = new ArrayList<>();     // permissions user previously granted
        // building permission list
        for (String s : StringUtils.tokenizeToStringArray(scope, " ")) {
            if (OidcScopes.OPENID.equals(s)) continue; // sign-in itself, nothing to explain
            ScopeView view = new ScopeView(s, DESCRIPTIONS.getOrDefault(s, s));
            (already.contains(s) ? approved : toApprove).add(view);
        }
        return new ConsentView(clientId, client.getClientName(), state, principalName, toApprove, approved);
    }
}
