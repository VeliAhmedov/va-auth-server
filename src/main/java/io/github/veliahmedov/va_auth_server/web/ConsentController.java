package io.github.veliahmedov.va_auth_server.web;

import io.github.veliahmedov.va_auth_server.consent.ConsentService;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@Controller
public class ConsentController {

    private final ConsentService consentService;

    public ConsentController(ConsentService consentService) {
        this.consentService = consentService;
    }

    @GetMapping("/oauth2/consent")
    String consent(Principal principal, Model model,
                   @RequestParam(OAuth2ParameterNames.CLIENT_ID) String clientId,
                   @RequestParam(OAuth2ParameterNames.SCOPE) String scope,
                   @RequestParam(OAuth2ParameterNames.STATE) String state) {
        model.addAttribute("consent", consentService.buildView(clientId, scope, state, principal.getName()));
        return "consent";
    }
}
