package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class WhatsAppPhoneNumberResponse {

    @JsonProperty("data")
    private List<PhoneNumberData> phoneNumberDataList;

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PhoneNumberData {
        @JsonProperty("verified_name")
        private String verifiedName;

        @JsonProperty("display_phone_number")
        private String displayPhoneNumber;

        private String id;

        @JsonProperty("quality_rating")
        private String qualityRating;

        private String status;
    }
}