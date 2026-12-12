package org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.services;

import lombok.RequiredArgsConstructor;
import org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.dto.OAuth2RegisterForm;
import org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.dto.RegisterForm;
import org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.entities.Role;
import org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.entities.User;
import org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.entities.UserIdentity;
import org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.oauth2.PendingOAuth2Registration;
import org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.repositories.RoleRepository;
import org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.repositories.UserIdentityRepository;
import org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserRegistrationService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserIdentityRepository userIdentityRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User registerLocal(RegisterForm form) {
        if (userRepository.existsByUsername(form.getUsername())) {
            throw new IllegalArgumentException("El nombre de usuario ya está en uso.");
        }
        if (userRepository.existsByEmail(form.getEmail())) {
            throw new IllegalArgumentException("El correo electrónico ya está registrado.");
        }

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new IllegalStateException("No existe el rol ROLE_USER en la base de datos."));

        User user = new User();
        user.setUsername(form.getUsername().trim());
        user.setEmail(form.getEmail().trim());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setFirstName(form.getFirstName());
        user.setLastName(form.getLastName());
        user.setEnabled(true);
        user.setRoles(Set.of(userRole));

        return userRepository.save(user);
    }

    @Transactional
    public User registerOAuth2(PendingOAuth2Registration pending, OAuth2RegisterForm form) {
        String username = form.getUsername().trim();
        // Si el proveedor garantiza el email, prevalece el del proveedor aunque se intente modificar en el POST
        String email = (pending.isEmailVerified() && pending.getEmail() != null && !pending.getEmail().isBlank())
                ? pending.getEmail().trim()
                : form.getEmail().trim();

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("El nombre de usuario ya está en uso.");
        }
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("El correo electrónico ya está registrado.");
        }

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new IllegalStateException("No existe el rol ROLE_USER en la base de datos."));

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(null); // Sin contraseña local
        user.setFirstName(pending.getName());
        user.setEnabled(true);
        user.setRoles(Set.of(userRole));

        User savedUser = userRepository.save(user);

        UserIdentity identity = new UserIdentity();
        identity.setProvider(pending.getProvider());
        identity.setProviderUserId(pending.getProviderUserId());
        identity.setProviderUsername(pending.getProviderUsername());
        identity.setEmail(pending.getEmail());
        identity.setAvatarUrl(pending.getAvatarUrl());
        identity.setLinkedAt(LocalDateTime.now());
        identity.setLastLoginAt(LocalDateTime.now());
        identity.setUser(savedUser);

        userIdentityRepository.save(identity);
        return savedUser;
    }

    public String suggestUsername(PendingOAuth2Registration pending) {
        String raw = pending.getProviderUsername();
        if (raw == null || raw.isBlank()) {
            raw = pending.getEmail();
        }
        if (raw == null || raw.isBlank()) {
            raw = pending.getName();
        }
        if (raw == null || raw.isBlank()) {
            raw = "user";
        }

        // Si es un email, quedarse con la parte anterior a la @
        int atIndex = raw.indexOf('@');
        if (atIndex > 0) {
            raw = raw.substring(0, atIndex);
        }

        // Eliminar caracteres no válidos y limitar longitud
        String base = raw.toLowerCase().replaceAll("[^a-z0-9._-]", "");
        if (base.isBlank()) {
            base = "user";
        }
        if (base.length() > 40) {
            base = base.substring(0, 40);
        }

        // Si ya existe, añadir un número correlativo (albrtgc1, albrtgc2...)
        String candidate = base;
        int suffix = 1;
        while (userRepository.existsByUsername(candidate)) {
            candidate = base + suffix;
            suffix++;
        }
        return candidate;
    }
}