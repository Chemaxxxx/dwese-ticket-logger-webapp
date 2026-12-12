package org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.oauth2;

import java.util.Map;

public class GitHubUserInfo extends OAuth2UserInfo {

    public GitHubUserInfo(Map<String, Object> attributes) {
        super(attributes);
    }

    @Override
    public String getProvider() {
        return "github";
    }

    @Override
    public String getId() {
        return getString("id");
    }

    @Override
    public String getUsername() {
        return getString("login");
    }

    @Override
    public String getEmail() {
        return getString("email");
    }

    @Override
    public boolean isEmailVerified() {
        // GitHub solo devuelve el email si el usuario lo tiene marcado como público
        return false;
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