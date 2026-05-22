package com.power.common.jwt;

import com.power.common.exception.BusinessException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.Map;

/**
 * JWT 工具类。
 */
public class JwtUtil {

    private JwtUtil() {
    }

    public static String generateToken(String subject, Map<String, Object> claims, JwtProperties properties) {
        Date now = new Date();
        Date exp = new Date(now.getTime() + properties.getExpirationMs());
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(exp)
                .signWith(SignatureAlgorithm.HS256, properties.getSecret())
                .compact();
    }

    public static Claims parseToken(String token, JwtProperties properties) {
        try {
            return Jwts.parser()
                    .setSigningKey(properties.getSecret())
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            throw new BusinessException("token无效或已过期");
        }
    }
}
