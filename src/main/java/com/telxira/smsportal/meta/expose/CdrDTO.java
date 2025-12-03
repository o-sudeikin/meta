package com.telxira.smsportal.meta.expose;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CdrDTO {

    @JsonProperty("createDateTime")
    private String sentTime;

    private Long createDateTimestamp;

    @JsonProperty("sender")
    private String senderId;

    private String receiver;

    @JsonProperty("destinationName")
    private String destination;

    private String account;
    private BigDecimal rate;

    @JsonProperty("lastStatusTime")
    private String statusTime;

    private Long lastStatusTimestamp;

    @JsonProperty("lastStatus")
    private String status;

    private String statusDetails;
}
