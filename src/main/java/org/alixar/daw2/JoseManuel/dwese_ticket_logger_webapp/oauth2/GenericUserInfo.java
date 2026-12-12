package org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.oauth2;

import java.util.Map;

public class GenericUserInfo extends OAuth2UserInfo {

    private final String provider;
    private final String defaultName;

    public GenericUserInfo(String registrationId, String defaultName, Map<String, Object> attributes) {
        super(attributes);
        this.provider = registrationId != null ? registrationId.toLowerCase() : "unknown";
        this.defaultName = defaultName;
    }

    @Override
    public String getProvider() {
        return provider;
    }

    @Override
    public String getId() {
        String id = firstNonNull("sub", "id");
        return id != null ? id : defaultName;
    }

    @Override
    public String getUsername() {
        String username = firstNonNull("preferred_username", "login", "username", "email");
        return username != null ? username : getId();
    }

    @Override
    public String getEmail() {
        return getString("email");
    }

    @Override
    public boolean isEmailVerified() {
        return getBoolean("email_verified") || getBoolean("verified");
    }

    @Override
    public String getName() {
        String name = firstNonNull("name", "global_name");
        return name != null ? name : getUsername();
    }

    @Override
    public String getAvatarUrl() {
        return firstNonNull("picture", "avatar_url", "avatar");
    }

    private String firstNonNull(String... keys) {
        for (String key : keys) {
            String value = getString(key);
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}