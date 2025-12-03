package com.telxira.smsportal.meta.authorization.core.domain;

import com.telxira.smsportal.meta.expose.Encodable;

public enum Role implements Encodable {
  ROLE_USER, ROLE_ADMIN,
  ROLE_CHANNEL_WHATSAPP,
  ROLE_CHANNEL_MESSENGER,
  ROLE_CHANNEL_INSTAGRAM;

  @Override
  public String encode() {
    return this.toString();
  }
}
