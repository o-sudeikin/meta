package com.telxira.smsportal.meta.expose;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Builder
@Getter
public class UnreadMessageCountDTO {
    private String targetId;
    private String accountId;
    private List<String> messages;
}
