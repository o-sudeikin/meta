package com.telxira.smsportal.meta.outbound.meta.messenger.model;

import lombok.Builder;

@Builder
public record MessengerBusinessProfileData(
        String about,
        String email,
        String website,
        String attire,
        String bio,
        String location,
        String hours
) {
    // empty by design
}
