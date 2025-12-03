package com.telxira.smsportal.meta.authorization;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import java.util.Collections;
import java.util.Date;

public class BackendTokenGenerator {

    static final long EXPIRATION_TIME = 864_000_000; // 10 days
    static final String SECRET = "ThisIsSecretForJWTHS512SignatureAlgorithmThatMUSTHave64ByteLength";

    public static String createAdminTokenWithAppId(String username, String appId) {
        return Jwts.builder()
                .setSubject(username)
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .addClaims(Collections.singletonMap("appId", appId))
                .addClaims(Collections.singletonMap("role", Collections.singletonList("ROLE_ADMIN")))
                .addClaims(Collections.singletonMap("customerUUID", "b359c6b7-2df4-48b9-8f1c-906acbdec67d"))
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes()))
                .compact();
    }

    public static String createUserTokenWithAppId(String username, String appId, String customerUUID) {
        return Jwts.builder()
                .setSubject(username)
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .addClaims(Collections.singletonMap("appId", appId))
                .addClaims(Collections.singletonMap("role", Collections.singletonList("ROLE_USER")))
                .addClaims(Collections.singletonMap("customerUUID", customerUUID))
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes()))
                .compact();
    }
}
