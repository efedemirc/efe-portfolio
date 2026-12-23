package com.efedemirc.portfolio.admin;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Service;

/** Issues and checks the signed login token. */
@Service
public class AdminTokenService {

    static final Duration LIFETIME = Duration.ofHours(2);
    private static final String ISSUER = "efe-portfolio";

    private final AdminCredentials credentials;
    private final Clock clock;
    private final JwtEncoder encoder;
    private final JwtDecoder decoder;

    public AdminTokenService(AdminCredentials credentials, Clock clock) {
        this.credentials = credentials;
        this.clock = clock;
        this.encoder = NimbusJwtEncoder.withSecretKey(credentials.signingKey())
                .algorithm(MacAlgorithm.HS256)
                .build();
        NimbusJwtDecoder nimbusDecoder = NimbusJwtDecoder.withSecretKey(credentials.signingKey())
                .macAlgorithm(MacAlgorithm.HS256) // no other algorithm is accepted
                .build();
        nimbusDecoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(ISSUER));
        this.decoder = nimbusDecoder;
    }

    public String issue() {
        Instant now = clock.instant();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .subject(credentials.username())
                .issuedAt(now)
                .expiresAt(now.plus(LIFETIME))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    /** Returns the username, or nothing if the token is invalid, expired or for a former admin name. */
    public Optional<String> verify(String token) {
        try {
            Jwt jwt = decoder.decode(token);
            return Optional.ofNullable(jwt.getSubject()).filter(credentials::isAdmin);
        } catch (JwtException invalid) {
            return Optional.empty();
        }
    }
}
