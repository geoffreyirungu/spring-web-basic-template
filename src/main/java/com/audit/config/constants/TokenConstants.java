package com.audit.config.constants;

import java.time.Duration;
import java.time.ZoneId;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;

public class TokenConstants {
    private TokenConstants(){}

    public static final ZoneId NAIROBI_ZONE_ID = ZoneId.of("Africa/Nairobi");
    public static final Duration ACCESS_TOKEN_DURATION = Duration.ofMinutes(15);
    public static final Duration REFRESH_TOKEN_DURATION = Duration.ofHours(8);
    public static final Duration TWO_FA_TOKEN_DURATION = Duration.ofMinutes(5);
    public static final Duration INACTIVITY_TIMEOUT_DURATION = Duration.ofMinutes(30);

    public static final MacAlgorithm JWS_MAC_ALGORITHM = MacAlgorithm.HS256;
    public static final String MAC_ALGORITHM_STRING = "HmacSHA256";
    public static final SignatureAlgorithm JWS_ALGORITHM = SignatureAlgorithm.PS512;
}
