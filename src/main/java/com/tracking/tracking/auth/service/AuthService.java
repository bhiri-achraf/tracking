package com.tracking.tracking.auth.service;

import com.tracking.tracking.auth.dto.LoginRequest;
import com.tracking.tracking.auth.dto.RefreshRequest;
import com.tracking.tracking.auth.dto.RegisterRequest;
import com.tracking.tracking.auth.dto.TokenResponse;
import com.tracking.tracking.auth.session.service.SessionService;
import com.tracking.tracking.common.exception.ConflictException;
import com.tracking.tracking.common.exception.UnauthorizedException;
import com.tracking.tracking.user.dto.UserResponse;
import com.tracking.tracking.user.entity.User;
import com.tracking.tracking.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final SessionService sessionService;
    private final String fakeHash;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, SessionService sessionService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.sessionService = sessionService;
        this.fakeHash = passwordEncoder.encode("nobody has this password");
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Email already exists");
        }
        User user = new User();
        user.setEmail(email);
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public TokenResponse login(LoginRequest request, String userAgent, String ip) {
        User user = userRepository.findByEmail(request.email().toLowerCase(Locale.ROOT)).orElse(null);

        // unknown email: check a fake hash, so the answer takes the same time
        String hash = user == null || user.getPasswordHash() == null ? fakeHash : user.getPasswordHash();
        boolean passwordOk = passwordEncoder.matches(request.password(), hash);

        if (user == null || user.getPasswordHash() == null || !passwordOk || !user.isActive()) {
            throw new UnauthorizedException("Wrong email or password");
        }
        user.setLastLoginAt(Instant.now());
        String refreshToken = sessionService.open(user, userAgent, ip);
        return new TokenResponse(jwtService.createAccessToken(user), refreshToken);
    }

    @Transactional
    public TokenResponse refresh(RefreshRequest request) {
        SessionService.Renewed renewed = sessionService.renew(request.refreshToken());
        return new TokenResponse(jwtService.createAccessToken(renewed.user()), renewed.refreshToken());
    }

    @Transactional
    public void logout(RefreshRequest request) {
        sessionService.close(request.refreshToken());
    }
}
