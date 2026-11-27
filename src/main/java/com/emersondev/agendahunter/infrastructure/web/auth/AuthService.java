package com.emersondev.agendahunter.infrastructure.web.auth;

import com.emersondev.agendahunter.domain.exception.DomainException;
import com.emersondev.agendahunter.domain.model.Practicante;
import com.emersondev.agendahunter.domain.repository.PracticanteRepository;
import com.emersondev.agendahunter.infrastructure.config.security.JwtService;
import com.emersondev.agendahunter.infrastructure.config.security.PracticanteUserDetails;
import com.emersondev.agendahunter.infrastructure.persistence.refreshtoken.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final PracticanteRepository practicanteRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());

        if (practicanteRepository.buscarPorEmail(normalizedEmail).isPresent()) {
            log.warn("Intento de registro fallido: correo duplicado");
            throw DomainException.conflict("El correo electrónico ya se encuentra registrado.");
        }

        var practicante = new Practicante(
                UUID.randomUUID(),
                request.getNombre().trim(),
                normalizedEmail,
                passwordEncoder.encode(request.getPassword())
        );
        practicanteRepository.guardar(practicante);
        log.info("Practicante registrado exitosamente con ID: {}", practicante.getId());

        return buildAuthResponse(practicante);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
        );

        var practicante = practicanteRepository.buscarPorEmail(normalizedEmail)
                .orElseThrow(() -> DomainException.notFound("Practicante no encontrado"));
        log.info("Login exitoso para el practicante ID: {}", practicante.getId());

        return buildAuthResponse(practicante);
    }

    @Transactional(noRollbackFor = DomainException.class)
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        UUID practicanteId = refreshTokenService.validarYExtraerPracticanteId(request.getRefreshToken());

        var practicante = practicanteRepository.buscarPorId(practicanteId)
                .orElseThrow(() -> DomainException.notFound("Practicante no encontrado"));

        log.info("Token renovado exitosamente para practicante ID: {}", practicante.getId());
        return buildAuthResponse(practicante);
    }

    @Transactional
    public void logout(UUID practicanteId) {
        refreshTokenService.revocarRefreshToken(practicanteId);
        log.info("Logout ejecutado para practicante ID: {}", practicanteId);
    }

    private AuthResponse buildAuthResponse(Practicante practicante) {
        var userDetails = new PracticanteUserDetails(practicante);
        var accessToken = jwtService.generateToken(userDetails);
        var refreshToken = refreshTokenService.crearRefreshToken(practicante.getId());

        return AuthResponse.builder()
                .token(accessToken)
                .refreshToken(refreshToken)
                .practicante(PracticanteDTO.from(practicante))
                .build();
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
