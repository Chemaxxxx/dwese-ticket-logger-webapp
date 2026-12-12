package org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.oauth2;

import java.util.Map;

public class GoogleUserInfo extends OAuth2UserInfo {

    public GoogleUserInfo(Map<String, Object> attributes) {
        super(attributes);
    }

    @Override
    public String getProvider() {
        return "google";
    }

    @Override
    public String getId() {
        return getString("sub");
    }

    @Override
    public String getUsername() {
        return getString("email");
    }

    @Override
    public String getEmail() {
        return getString("email");
    }

    @Override
    public boolean isEmailVerified() {
        return getBoolean("email_verified");
    }

    @Override
    public String getName() {
        return getString("name");
    }

    @Override
    public String getAvatarUrl() {
        return getString("picture");
    }
}