package org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.oauth2;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Component("oauth2Catalog")
public class OAuth2ProviderCatalog {

    public static final Map<String, String[]> STYLES = Map.of(
            "github", new String[]{"bi-github", "btn-github"},
            "gitlab", new String[]{"bi-gitlab", "btn-gitlab"},
            "google", new String[]{"bi-google", "btn-google"},
            "discord", new String[]{"bi-discord", "btn-discord"},
            "bitbucket", new String[]{"bi-bitbucket", "btn-bitbucket"}
    );

    private static final String[] DEFAULT_STYLE = new String[]{"bi-box-arrow-in-right", "btn-oauth-generic"};

    private final ClientRegistrationRepository clients;

    public OAuth2ProviderCatalog(@Autowired(required = false) ClientRegistrationRepository clients) {
        this.clients = clients;
    }

    @PostConstruct
    public void logConfiguredProviders() {
        log.info("Proveedores OAuth2 configurados: {}", getActiveProviderIds());
    }

    public List<ClientRegistration> getActiveRegistrations() {
        List<ClientRegistration> registrations = new ArrayList<>();
        if (clients instanceof Iterable<?> iterable) {
            for (Object item : iterable) {
                if (item instanceof ClientRegistration registration) {
                    registrations.add(registration);
                }
            }
        }
        return registrations;
    }

    public List<String> getActiveProviderIds() {
        return getActiveRegistrations().stream()
                .map(ClientRegistration::getRegistrationId)
                .toList();
    }

    public String getIcon(String provider) {
        if (provider == null) {
            return DEFAULT_STYLE[0];
        }
        return STYLES.getOrDefault(provider.toLowerCase(), DEFAULT_STYLE)[0];
    }

    public String getButtonClass(String provider) {
        if (provider == null) {
            return DEFAULT_STYLE[1];
        }
        return STYLES.getOrDefault(provider.toLowerCase(), DEFAULT_STYLE)[1];
    }

    public String getDisplayName(String provider) {
        if (provider == null || provider.isBlank()) {
            return "Proveedor";
        }
        for (ClientRegistration reg : getActiveRegistrations()) {
            if (reg.getRegistrationId().equalsIgnoreCase(provider)) {
                return reg.getClientName();
            }
        }
        return provider.substring(0, 1).toUpperCase() + provider.substring(1).toLowerCase();
    }
}