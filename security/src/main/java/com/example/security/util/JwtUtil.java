package com.example.security.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.log4j.Log4j2;


import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.Map;

@Log4j2
public class JwtUtil {

    // HS256용으로 충분히 긴 키(32바이트 이상 권장)
    public static String key = "1234567890123456789012345678901234567890";

    public static String generateToken(Map<String, Object> claims, int min) {

        SecretKey signingKey =
                Keys.hmacShaKeyFor(JwtUtil.key.getBytes(StandardCharsets.UTF_8));

        ZonedDateTime now = ZonedDateTime.now();

        return Jwts.builder()
                .setHeaderParam("typ", "JWT")
                .setClaims(claims)
                .setIssuedAt(Date.from(now.toInstant()))
                .setExpiration(Date.from(now.plusMinutes(min).toInstant()))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public static Map<String, Object> validateToken(String token) {
        Map<String, Object> claim = null;

        try {
            SecretKey key = Keys.hmacShaKeyFor(JwtUtil.key.getBytes(StandardCharsets.UTF_8));
            claim = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch(MalformedJwtException malformedJwtException) {
            throw new CustomJwtException("MalFormed");
        } catch(ExpiredJwtException expiredJwtException) {
            throw new CustomJwtException("Expired");
        } catch(InvalidClaimException invalidClaimException) {
            throw new CustomJwtException("Invalid");
        } catch(JwtException jwtException) {
            throw new CustomJwtException("JWTError");
        } catch(Exception e) {
            throw new CustomJwtException("Error");
        }

        return claim;
    }
}