package org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.oauth2;

import java.util.Map;

public abstract class OAuth2UserInfo {

    protected final Map<String, Object> attributes;

    protected OAuth2UserInfo(Map<String, Object> attributes) {
        this.attributes = attributes;
    }

    public Map<String, Object> getAttributes() {
        return attributes;
    }

    public abstract String getProvider();

    public abstract String getId();

    public abstract String getUsername();

    public abstract String getEmail();

    public abstract boolean isEmailVerified();

    public abstract String getName();

    public abstract String getAvatarUrl();

    // Métodos auxiliares para leer atributos de forma segura en las subclases
    protected String getString(String key) {
        Object value = attributes != null ? attributes.get(key) : null;
        return value != null ? value.toString() : null;
    }

    protected boolean getBoolean(String key) {
        Object value = attributes != null ? attributes.get(key) : null;
        if (value instanceof Boolean b) {
            return b;
        }
        return value != null && Boolean.parseBoolean(value.toString());
    }
}