package org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.oauth2;

import java.util.Map;

public class GitlabUserInfo extends OAuth2UserInfo {

    public GitlabUserInfo(Map<String, Object> attributes) {
        super(attributes);
    }

    @Override
    public String getProvider() {
        return "gitlab";
    }

    @Override
    public String getId() {
        return getString("id");
    }

    @Override
    public String getUsername() {
        return getString("username");
    }

    @Override
    public String getEmail() {
        return getString("email");
    }

    @Override
    public boolean isEmailVerified() {
        return attributes != null && attributes.get("confirmed_at") != null;
    }

    @Override
    public String getName() {
        return getString("name");
    }

    @Override
    public String getAvatarUrl() {
        return getString("avatar_url");
    }
}