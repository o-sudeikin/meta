package com.telxira.smsportal.meta.authorization.outbound;

import com.telxira.smsportal.meta.authorization.core.require.JWTTokenUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;

import java.security.Key;
import java.util.Optional;

@Slf4j
public class JWTTokenUtilImpl implements JWTTokenUtil {

  public JWTTokenUtilImpl(String secret) {
    this.publicKey = Keys.hmacShaKeyFor(secret.getBytes());
  }

  private final Key publicKey;

  public Claims getAllClaims(String token) {
    Optional<Claims> maybeClaims = Optional.ofNullable(parseClaims(token)).map(jws -> (Claims) jws.getBody());
    return maybeClaims.orElse(Jwts.claims());
  }

  public String getUsername(String token) {
    Claims allClaims = getAllClaims(token);
    return allClaims.getSubject() != null ? allClaims.getSubject() : (String) allClaims.get(CUSTOMER_UUID);
  }

  public Boolean validate(String token) {
    return parseClaims(token) != null;
  }

  private Jws<?> parseClaims(String token) {
    return Jwts.parserBuilder().setSigningKey(publicKey).build().parseClaimsJws(token);
  }

}
