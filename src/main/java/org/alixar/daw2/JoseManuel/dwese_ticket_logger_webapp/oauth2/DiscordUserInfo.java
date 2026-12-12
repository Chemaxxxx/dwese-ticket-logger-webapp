package org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.oauth2;

import java.util.Map;

public class DiscordUserInfo extends OAuth2UserInfo {

    public DiscordUserInfo(Map<String, Object> attributes) {
        super(attributes);
    }

    @Override
    public String getProvider() {
        return "discord";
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
        return getBoolean("verified");
    }

    @Override
    public String getName() {
        String globalName = getString("global_name");
        return globalName != null ? globalName : getUsername();
    }

    @Override
    public String getAvatarUrl() {
        String id = getId();
        String avatar = getString("avatar");
        if (id != null && avatar != null) {
            return "https://cdn.discordapp.com/avatars/" + id + "/" + avatar + ".png";
        }
        return null;
    }
}