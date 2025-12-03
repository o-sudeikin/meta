package com.telxira.smsportal.meta.outbound.meta.model;

public interface AuthorizedRequest {

    String accessToken();

    default String authorization() {
        return "Bearer " + accessToken();
    }
}
