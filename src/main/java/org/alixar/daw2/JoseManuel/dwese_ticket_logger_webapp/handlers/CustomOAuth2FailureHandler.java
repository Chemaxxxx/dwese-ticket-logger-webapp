package org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.handlers;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomOAuth2FailureHandler implements AuthenticationFailureHandler {

    public static final String OAUTH2_ERROR_MESSAGE = "OAUTH2_ERROR_MESSAGE";

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception) throws IOException, ServletException {

        String errorMessage = resolveErrorMessage(exception);

        // 1. Limpiar el contexto de seguridad
        SecurityContextHolder.clearContext();

        // 2. Invalidar la sesión actual si existe
        HttpSession existingSession = request.getSession(false);
        if (existingSession != null) {
            existingSession.invalidate();
        }

        // 3. Crear sesión limpia para guardar el mensaje de error y redirigir a /login
        HttpSession newSession = request.getSession(true);
        newSession.setAttribute(OAUTH2_ERROR_MESSAGE, errorMessage);

        response.sendRedirect("/login");
    }

    private String resolveErrorMessage(AuthenticationException exception) {
        if (exception instanceof DisabledException) {
            return "Tu cuenta de usuario está deshabilitada.";
        }

        if (exception instanceof OAuth2AuthenticationException oauthEx) {
            String errorCode = oauthEx.getError().getErrorCode();
            return switch (errorCode) {
                case "access_denied" -> "Has cancelado el inicio de sesión en el proveedor externo.";
                case "user_disabled" -> "Tu cuenta de usuario está deshabilitada.";
                case "invalid_client", "unauthorized_client", "invalid_token" ->
                        "Error de credenciales del proveedor OAuth2. Revisa la configuración en el fichero .env.";
                default -> "No se pudo iniciar sesión con el proveedor externo (" + errorCode + ").";
            };
        }

        return "Error inesperado durante la autenticación con el proveedor externo.";
    }
}