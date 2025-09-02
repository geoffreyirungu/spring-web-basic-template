package com.audit.utils;

import static com.audit.config.constants.TokenConstants.ACCESS_TOKEN_DURATION;
import static com.audit.config.constants.TokenConstants.INACTIVITY_TIMEOUT_DURATION;
import static com.audit.config.constants.TokenConstants.JWS_MAC_ALGORITHM;
import static com.audit.config.constants.TokenConstants.REFRESH_TOKEN_DURATION;

import java.time.Duration;
import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import com.audit.config.TokenConfig;
import com.audit.config.enums.TokenType;
import com.audit.model.entity.user_management.Token;
import com.audit.model.entity.user_management.User;
import com.audit.model.repo.TokenRepository;
import com.audit.model.repo.UserRepository;
import com.github.f4b6a3.ulid.UlidCreator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.JWTParser;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class JWTUtils {
    
    private final TokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final JwtEncoder encoder;
    private final TokenConfig tokenConfig;

    private String generateToken(User user,Duration duration, TokenType tokenType){
        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(duration.toSeconds());
        String jti = UlidCreator.getUlid().toLowerCase();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuedAt(now)
                .expiresAt(expiry)
                .subject(user.getId())
                .id(jti)
                .claim("type", tokenType.toString())
                .claim("email", user.getEmail())
                .issuer(tokenConfig.getNativeIssuer())
                .build();
        JwsHeader header = JwsHeader.with(JWS_MAC_ALGORITHM).build();

        JwtEncoderParameters jwtEncoderParameters = JwtEncoderParameters.from(header, claims);
        String token = encoder.encode(jwtEncoderParameters).getTokenValue();

        Token tokenEntity = Token.builder()
                .id(jti)
                .user(user)
                .value(token)
                .type(tokenType.toString())
                .issuedAt(now)
                .expiresAt(expiry)
                .lastUsedAt(now)
                .build();

        tokenRepository.save(tokenEntity);

        return token;
    }

    private void revokeAllAccessTokens(User user){
        tokenRepository.deleteAllByUserAndType(user, TokenType.ACCESS.toString());
    }

    private void revokeAllForeignTokens(User user){
        tokenRepository.deleteAllByUserAndType(user, TokenType.FOREIGN.toString());
    }

    private void revokeAllRefreshTokens(User user){
        tokenRepository.deleteAllByUserAndType(user, TokenType.REFRESH.toString());
    }

    @Transactional
    public void revokeAllExistingTokens(User user){
        revokeAllForeignTokens(user);
        revokeAllAccessTokens(user);
        revokeAllRefreshTokens(user);
    }

    public String generateAccessToken(User user){
        return generateToken(user, ACCESS_TOKEN_DURATION, TokenType.ACCESS);
    }

    public String generateRefreshToken(User user){
        return generateToken(user, REFRESH_TOKEN_DURATION, TokenType.REFRESH);
    }

    public String generateRefreshToken(Jwt token){
        User user = userRepository.findById(token.getSubject())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found."));
        return generateToken(user, REFRESH_TOKEN_DURATION, TokenType.REFRESH);
    }

    public String refreshAccessToken(Jwt refreshToken){
        if(!refreshToken.getClaimAsString("type").equals(TokenType.REFRESH.toString()))
            throw new BadCredentialsException("Invalid token");

        User user = userRepository.findById(refreshToken.getSubject())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found."));
        revokeAllRefreshTokens(user);
        revokeAllAccessTokens(user);
        return generateAccessToken(user);
    }

    @SneakyThrows
    public void validateToken(String tokenString){

        JWTClaimsSet claims = JWTParser.parse(tokenString).getJWTClaimsSet();
        String nativeIssuer = tokenConfig.getNativeIssuer();
        String issuer = claims.getIssuer();
        String tokenId = issuer.equals(nativeIssuer)
                            ? claims.getJWTID()
                            : claims.getStringClaim("sid");

        boolean foreignTokenInvalid = !issuer.equals(nativeIssuer)
                                        &&
                                        tokenRepository.tokenExists(tokenId, true);
        
        if(foreignTokenInvalid)
            throw new BadCredentialsException("Invalid token");
        
        if(!issuer.equals(nativeIssuer))
            return;

        Token token = tokenRepository.findById(tokenId)
                .orElseThrow(() -> new BadCredentialsException("Invalid token"));
        
        if(token.getType().equals(TokenType.ACCESS.toString()))  
            return;
        
        Instant lastUsed = token.getLastUsedAt();
        Instant timeout = lastUsed.plusSeconds(INACTIVITY_TIMEOUT_DURATION.toSeconds());
        Instant now = Instant.now();

        if(timeout.isBefore(now)){
            // Token inactive for too long - reject
            tokenRepository.delete(token);
            throw new CredentialsExpiredException("Token inactive for too long");
        }

        token.setLastUsedAt(now);
        tokenRepository.save(token);

    }

    public void saveForeignToken(Jwt jwt, User user){

        if(jwt.getClaimAsString("iss").equals(tokenConfig.getNativeIssuer()))
            return;
        
        String tokenId = jwt.getClaimAsString("sid");

        if(tokenRepository.existsById(tokenId))
            return;

        Token tokenEntity = Token.builder()
                .id(tokenId)
                .user(user)
                .value(jwt.getTokenValue())
                .type(TokenType.FOREIGN.toString())
                .issuedAt(jwt.getIssuedAt())
                .expiresAt(jwt.getExpiresAt())
                .lastUsedAt(Instant.now())
                .build();

        tokenRepository.save(tokenEntity);
        log.info("Foreign token saved.");
    }

    public User getCurrentUser(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        return userRepository.findByEmailIgnoreCase(username).orElse(null);
    }


}
