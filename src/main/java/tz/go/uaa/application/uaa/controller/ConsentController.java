package tz.go.uaa.application.uaa.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Controller
public class ConsentController {

    private static final Map<String, ScopeInfo> SCOPE_META = Map.of(
            "openid", new ScopeInfo("&#128273;", "Verify your identity"),
            "profile", new ScopeInfo("&#128100;", "Access your name and profile info"),
            "email", new ScopeInfo("&#9993;", "Read your email address"),
            "address", new ScopeInfo("&#127968;", "Read your address"),
            "phone", new ScopeInfo("&#128222;", "Read your phone number"),
            "read", new ScopeInfo("&#128065;", "Read data on your behalf"),
            "write", new ScopeInfo("&#9998;", "Write data on your behalf")
    );

    @GetMapping("/oauth2/consent")
    public String consentPage(@RequestParam("client_id") String clientId, @RequestParam("state") String state,
                              @RequestParam(value = "scope", required = false, defaultValue = "") String scopeParam,
                              @RequestParam(value = "principal", required = false, defaultValue = "") String principal,
                              Model model) {

        List<ScopeItem> scopes = Arrays.stream(scopeParam.split("\\s+"))
                .filter(s -> !s.isBlank())
                .map(s -> {
                    ScopeInfo meta = SCOPE_META.getOrDefault(
                            s,
                            new ScopeInfo("&#128274;", s)
                    );
                    return new ScopeItem(
                            s,
                            meta.icon(),
                            meta.desc()
                    );
                })
                .toList();

        model.addAttribute("clientId", clientId);
        model.addAttribute("state", state);
        model.addAttribute("principal", principal);
        model.addAttribute("scopes", scopes);
        model.addAttribute(
                "userInitial",
                principal.isBlank() ? "?" :
                        String.valueOf(principal.charAt(0)).toUpperCase()
        );

        return "consent";
    }

    // ── Records ──────────────────────────────────────────────────────────────

    public record ScopeInfo(String icon, String desc) {
    }

    public record ScopeItem(String name, String icon, String desc) {
    }
}