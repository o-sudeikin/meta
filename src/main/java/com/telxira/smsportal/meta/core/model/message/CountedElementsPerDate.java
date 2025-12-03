package com.telxira.smsportal.meta.core.model.message;

import com.telxira.smsportal.meta.expose.ConversationCategory;

import java.time.LocalDateTime;

public interface CountedElementsPerDate {
    LocalDateTime getDate();

    Integer getCountryCode();

    ConversationCategory getCategory();

    Integer getCount();
}
