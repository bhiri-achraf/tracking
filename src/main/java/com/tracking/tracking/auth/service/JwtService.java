package com.tracking.tracking.auth.service;

import com.tracking.tracking.user.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class JwtService {

private  final JwtEncoder jwtEncoder;
private final Duration lifeTIme;

public  JwtService(JwtEncoder jwtEncoder, @Value("${app.jwt.access-token-minutes}") long minutes) {
    this.jwtEncoder = jwtEncoder;
    this.lifeTIme = Duration.ofMinutes(minutes);
}

public String createAccessToken(User user){
    Instant now = Instant.now();
    JwtClaimsSet claims = JwtClaimsSet.builder()
            .subject(user.getId().toString())
            .claim("role", user.getRole().name())
            .issuedAt(now)
            .expiresAt(now.plus(lifeTIme))
            .build();
    JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
    return jwtEncoder.encode(JwtEncoderParameters.from(header,claims)).getTokenValue();
}
}
