package org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.oauth2;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PendingOAuth2Registration implements Serializable {

    private String provider;
    private String providerUserId;
    private String providerUsername;
    private String email;
    private boolean emailVerified;
    private String name;
    private String avatarUrl;

    public static PendingOAuth2Registration from(OAuth2UserInfo info) {
        return new PendingOAuth2Registration(
                info.getProvider(),
                info.getId(),
                info.getUsername(),
                info.getEmail(),
                info.isEmailVerified(),
                info.getName(),
                info.getAvatarUrl()
        );
    }
}