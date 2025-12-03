package com.telxira.smsportal.meta.authorization.expose;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties("messagingapi.jjwt")
public class TokensConfig {
  private String secret;
}
