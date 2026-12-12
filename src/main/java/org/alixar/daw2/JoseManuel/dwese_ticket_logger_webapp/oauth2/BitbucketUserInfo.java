package org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.oauth2;

import java.util.Map;

public class BitbucketUserInfo extends OAuth2UserInfo {

    public BitbucketUserInfo(Map<String, Object> attributes) {
        super(attributes);
    }

    @Override
    public String getProvider() {
        return "bitbucket";
    }

    @Override
    public String getId() {
        Object accountId = attributes.get("account_id");
        if (accountId != null) {
            return accountId.toString();
        }
        Object uuid = attributes.get("uuid");
        return uuid != null ? uuid.toString() : null;
    }

    @Override
    public String getUsername() {
        Object username = attributes.get("username");
        return username != null ? username.toString() : null;
    }

    @Override
    public String getName() {
        Object displayName = attributes.get("display_name");
        return displayName != null ? displayName.toString() : getUsername();
    }

    @Override
    public String getEmail() {
        Object email = attributes.get("email");
        return email != null ? email.toString() : null;
    }

    @Override
    public boolean isEmailVerified() {
        return false;
    }

    @Override
    @SuppressWarnings("unchecked")
    public String getAvatarUrl() {
        Object linksObj = attributes.get("links");
        if (linksObj instanceof Map<?, ?> links) {
            Object avatarObj = links.get("avatar");
            if (avatarObj instanceof Map<?, ?> avatar) {
                Object href = avatar.get("href");
                return href != null ? href.toString() : null;
            }
        }
        return null;
    }
}