package org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.handlers.CustomOAuth2FailureHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    private final ClientRegistrationRepository clients;

    public LoginController(@Autowired(required = false) ClientRegistrationRepository clients) {
        this.clients = clients;
    }

    @GetMapping("/login")
    public String login(HttpServletRequest request, Model model) {
        model.addAttribute("providers", clients);

        HttpSession session = request.getSession(false);
        if (session != null) {
            Object oauth2Error = session.getAttribute(CustomOAuth2FailureHandler.OAUTH2_ERROR_MESSAGE);
            if (oauth2Error != null) {
                model.addAttribute("oauth2Error", oauth2Error.toString());
                session.removeAttribute(CustomOAuth2FailureHandler.OAUTH2_ERROR_MESSAGE);
            }
        }

        return "login";
    }
}