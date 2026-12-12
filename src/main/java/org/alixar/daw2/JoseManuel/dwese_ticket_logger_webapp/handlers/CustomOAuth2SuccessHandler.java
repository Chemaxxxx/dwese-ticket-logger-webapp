package org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.handlers;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.entities.User;
import org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.oauth2.OAuth2UserInfo;
import org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.oauth2.OAuth2UserInfoFactory;
import org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.oauth2.PendingOAuth2Registration;
import org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.services.OAuth2AccountService;
import org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.services.SignInService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CustomOAuth2SuccessHandler implements AuthenticationSuccessHandler {

    public static final String LINKING_USER_ID = "OAUTH2_LINKING_USER_ID";
    public static final String PENDING_REGISTRATION = "PENDING_OAUTH2_REGISTRATION";

    private final OAuth2AccountService accountService;
    private final SignInService signInService;
    private final CustomOAuth2FailureHandler failureHandler;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {

        OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) authentication;
        String provider = token.getAuthorizedClientRegistrationId();
        OAuth2UserInfo info = OAuth2UserInfoFactory.from(provider, token.getPrincipal());

        HttpSession session = request.getSession(false);
        Long linkingUserId = (session != null) ? (Long) session.getAttribute(LINKING_USER_ID) : null;

        // Caso A: el usuario ya tenía sesión y está vinculando una cuenta desde /accounts
        if (linkingUserId != null) {
            session.removeAttribute(LINKING_USER_ID);
            try {
                User linkedUser = accountService.link(linkingUserId, info);
                UserDetails userDetails = signInService.load(linkedUser.getUsername());
                signInService.signIn(userDetails, request, response);
                response.sendRedirect("/accounts?linked=" + provider);
            } catch (IllegalStateException ex) {
                response.sendRedirect("/accounts?error=link_failed");
            }
            return;
        }

        Optional<User> user = accountService.resolveUser(info);

        // Caso C: cuenta no registrada -> cerrar sesión temporal y enviar a completar registro
        if (user.isEmpty()) {
            signInService.signOut(request, response);
            HttpSession newSession = request.getSession(true);
            newSession.setAttribute(PENDING_REGISTRATION, PendingOAuth2Registration.from(info));
            response.sendRedirect("/register/oauth2");
            return;
        }

        // Caso B: login normal como usuario local con sus roles
        User localUser = user.get();
        if (!localUser.isEnabled()) {
            failureHandler.onAuthenticationFailure(
                    request,
                    response,
                    new OAuth2AuthenticationException(new OAuth2Error("user_disabled"))
            );
            return;
        }

        UserDetails userDetails = signInService.load(localUser.getUsername());
        signInService.signIn(userDetails, request, response);
        response.sendRedirect("/");
    }
}