package com.telxira.smsportal.meta.core.model.message;

import com.telxira.smsportal.meta.expose.ConversationCategory;

public interface CountedElements {
    Integer getCountryCode();

    ConversationCategory getCategory();

    Integer getCount();
}
