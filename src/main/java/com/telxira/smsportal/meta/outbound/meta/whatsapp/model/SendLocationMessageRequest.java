package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import static com.telxira.smsportal.meta.core.model.message.MessageType.LOCATION;

@Getter
public class SendLocationMessageRequest extends SendMessageRequest {

    private final Location location;

    @Builder
    public SendLocationMessageRequest(String to, String longitude, String latitude, String name, String address) {
        super(to, LOCATION);
        this.location = new Location(longitude, latitude, name, address);
    }

    @Getter
    @AllArgsConstructor
    public static class Location {
        private String longitude;
        private String latitude;
        private String name;
        private String address;

    }
}
