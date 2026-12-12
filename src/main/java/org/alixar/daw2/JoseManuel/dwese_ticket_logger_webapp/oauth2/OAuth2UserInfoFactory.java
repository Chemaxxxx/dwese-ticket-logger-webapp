package org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.oauth2;

import org.springframework.security.oauth2.core.user.OAuth2User;

public class OAuth2UserInfoFactory {

    private OAuth2UserInfoFactory() {
    }

    public static OAuth2UserInfo from(String registrationId, OAuth2User oAuth2User) {
        return switch (registrationId.toLowerCase()) {
            case "github" -> new GitHubUserInfo(oAuth2User.getAttributes());
            case "google" -> new GoogleUserInfo(oAuth2User.getAttributes());
            case "gitlab" -> new GitlabUserInfo(oAuth2User.getAttributes());
            case "discord" -> new DiscordUserInfo(oAuth2User.getAttributes());
            case "bitbucket" -> new BitbucketUserInfo(oAuth2User.getAttributes());
            default -> new GenericUserInfo(registrationId, oAuth2User.getName(), oAuth2User.getAttributes());
        };
    }
}