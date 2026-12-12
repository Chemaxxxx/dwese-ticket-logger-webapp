package org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.entities.User;
import org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.entities.UserIdentity;
import org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.oauth2.OAuth2UserInfo;
import org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.repositories.UserIdentityRepository;
import org.alixar.daw2.JoseManuel.dwese_ticket_logger_webapp.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OAuth2AccountService {

    private final UserIdentityRepository userIdentityRepository;
    private final UserRepository userRepository;


    @Transactional(readOnly = true)
    public List<UserIdentity> findByUserId(Long userId) {
        return userIdentityRepository.findByUserId(userId);
    }

    @Transactional
    public Optional<User> resolveUser(OAuth2UserInfo info) {
        // 1. Buscar si la cuenta externa ya está vinculada por (provider, provider_user_id)
        Optional<UserIdentity> existingIdentity =
                userIdentityRepository.findByProviderAndProviderUserId(info.getProvider(), info.getId());

        if (existingIdentity.isPresent()) {
            UserIdentity identity = existingIdentity.get();
            identity.setLastLoginAt(LocalDateTime.now());
            identity.setProviderUsername(info.getUsername());
            identity.setAvatarUrl(info.getAvatarUrl());
            userIdentityRepository.save(identity);
            return Optional.of(identity.getUser());
        }

        // 2. Si el proveedor garantiza que el email está verificado, vincular por email
        if (info.isEmailVerified() && info.getEmail() != null && !info.getEmail().isBlank()) {
            Optional<User> userByEmail = userRepository.findByEmail(info.getEmail());
            if (userByEmail.isPresent()) {
                User user = userByEmail.get();
                log.info("Vinculando automáticamente {} ({}) al usuario {} por email verificado.",
                        info.getProvider(), info.getUsername(), user.getUsername());
                link(user.getId(), info);
                return Optional.of(user);
            }
        }

        // 3. No hay coincidencia: pasará al registro OAuth2
        return Optional.empty();
    }

    @Transactional
    public User link(Long userId, OAuth2UserInfo info) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario local no encontrado: " + userId));

        // Regla 1: una cuenta externa no puede pertenecer a dos usuarios
        Optional<UserIdentity> existing =
                userIdentityRepository.findByProviderAndProviderUserId(info.getProvider(), info.getId());

        if (existing.isPresent()) {
            if (!existing.get().getUser().getId().equals(userId)) {
                throw new IllegalStateException("Esta cuenta externa ya está vinculada a otro usuario.");
            }
            return user;
        }

        // Regla 2: un usuario solo puede tener una cuenta de cada proveedor
        if (userIdentityRepository.existsByUserIdAndProvider(userId, info.getProvider())) {
            throw new IllegalStateException("Ya tienes una cuenta vinculada con este proveedor.");
        }

        UserIdentity identity = new UserIdentity();
        identity.setProvider(info.getProvider());
        identity.setProviderUserId(info.getId());
        identity.setProviderUsername(info.getUsername());
        identity.setEmail(info.getEmail());
        identity.setAvatarUrl(info.getAvatarUrl());
        identity.setLinkedAt(LocalDateTime.now());
        identity.setLastLoginAt(LocalDateTime.now());
        identity.setUser(user);

        userIdentityRepository.save(identity);
        return user;
    }

    @Transactional
    public void unlink(Long userId, Long identityId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario local no encontrado: " + userId));

        UserIdentity identity = userIdentityRepository.findByIdAndUserId(identityId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Identidad no encontrada o no pertenece al usuario."));

        // Regla 3: no se puede desvincular el último método de acceso de un usuario sin contraseña
        boolean hasLocalPassword = user.getPassword() != null && !user.getPassword().isBlank();
        long linkedCount = userIdentityRepository.countByUserId(userId);

        if (!hasLocalPassword && linkedCount <= 1) {
            throw new IllegalStateException("No puedes desvincular tu único método de acceso porque no tienes contraseña local.");
        }

        userIdentityRepository.delete(identity);
    }
}