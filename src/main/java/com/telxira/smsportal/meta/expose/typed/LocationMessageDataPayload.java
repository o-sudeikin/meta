package com.telxira.smsportal.meta.expose.typed;

import com.telxira.smsportal.meta.expose.IncomingMessageData;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.TypedMessagePayload;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import static com.telxira.smsportal.meta.core.model.message.MessageType.LOCATION;

@ToString(callSuper = true)
@Getter
@NoArgsConstructor
public class LocationMessageDataPayload
        extends TypedMessagePayload
        implements OutgoingMessageData.Payload, IncomingMessageData.Payload {

    private String longitude;
    private String latitude;
    private String name;
    private String address;

    @Builder
    private LocationMessageDataPayload(String longitude, String latitude, String name, String address) {
        super(LOCATION);
        this.longitude = longitude;
        this.latitude = latitude;
        this.name = name;
        this.address = address;
    }
}
