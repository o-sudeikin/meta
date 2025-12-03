package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum VerticalEnum {
    UNDEFINED("Undefined"),
    OTHER("Other"),
    AUTO("Auto"),
    BEAUTY("Beauty"),
    APPAREL("Apparel"),
    EDU("Education"),
    ENTERTAIN("Entertainment"),
    EVENT_PLAN("Event Planning"),
    FINANCE("Finance"),
    GROCERY("Grocery"),
    GOVT("Government"),
    HOTEL("Hotel"),
    HEALTH("Health"),
    NONPROFIT("Non-Profit"),
    PROF_SERVICES("Professional Services"),
    RETAIL("Retail"),
    TRAVEL("Travel"),
    RESTAURANT("Restaurant"),
    NOT_A_BIZ("Not a Business");
    private final String type;
}
