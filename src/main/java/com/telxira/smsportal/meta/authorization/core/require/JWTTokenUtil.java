package com.telxira.smsportal.meta.authorization.core.require;

import io.jsonwebtoken.Claims;

public interface JWTTokenUtil {

  String ROLE = "role";

  // these two are to be somewhat compliant with Score's JWT format
  // CUSTOMER_UUID is actually identifier of the user/customer
  String CUSTOMER_UUID = "customerUUID";

  Claims getAllClaims(String token);

  String getUsername(String token);

  Boolean validate(String token);
}
