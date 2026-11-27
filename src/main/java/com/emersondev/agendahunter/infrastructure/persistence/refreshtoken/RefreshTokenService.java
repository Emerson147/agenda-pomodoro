package com.emersondev.agendahunter.infrastructure.persistence.refreshtoken;

import com.emersondev.agendahunter.domain.exception.DomainException;
import com.emersondev.agendahunter.infrastructure.persistence.practicante.PracticanteJpaEntity;
import com.emersondev.agendahunter.infrastructure.persistence.practicante.SpringDataPracticanteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    private final SpringDataRefreshTokenRepository refreshTokenRepository;
    private final SpringDataPracticanteRepository practicanteRepository;

    @Transactional
    public String crearRefreshToken(UUID practicanteId) {
        if (!practicanteRepository.existsById(practicanteId)) {
            throw DomainException.notFound("Practicante no encontrado para crear refresh token");
        }
        PracticanteJpaEntity practicanteRef = practicanteRepository.getReferenceById(practicanteId);

        // ponytail: single active session per user; add session/device table when multi-device is required
        refreshTokenRepository.deleteByPracticanteId(practicanteId);

        String rawToken = generarTokenSeguro();
        RefreshTokenJpaEntity refreshToken = RefreshTokenJpaEntity.builder()
                .practicante(practicanteRef)
                .token(hashToken(rawToken))
                .expiryDate(Instant.now().plusMillis(refreshTokenExpiration))
                .build();

        refreshTokenRepository.save(refreshToken);
        log.info("Refresh token creado para practicante ID: {}", practicanteId);
        return rawToken;
    }

    @Transactional(noRollbackFor = DomainException.class)
    public UUID validarYExtraerPracticanteId(String rawToken) {
        String tokenHash = hashToken(rawToken);
        RefreshTokenJpaEntity refreshToken = refreshTokenRepository.findByToken(tokenHash)
                .orElseThrow(() -> DomainException.unauthorized("Refresh token inválido o no encontrado."));

        UUID practicanteId = refreshToken.getPracticante().getId();
        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(refreshToken);
            log.warn("Intento de uso de refresh token expirado para practicante ID: {}", practicanteId);
            throw DomainException.unauthorized("Refresh token expirado. Inicia sesión nuevamente.");
        }

        return practicanteId;
    }

    @Transactional
    public void revocarRefreshToken(UUID practicanteId) {
        refreshTokenRepository.deleteByPracticanteId(practicanteId);
        log.info("Refresh tokens revocados para practicante ID: {}", practicanteId);
    }

    static String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible en la JVM", e);
        }
    }

    private static String generarTokenSeguro() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
