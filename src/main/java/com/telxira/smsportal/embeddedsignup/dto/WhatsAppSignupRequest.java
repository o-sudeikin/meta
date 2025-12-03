package com.telxira.smsportal.embeddedsignup.dto;

public record WhatsAppSignupRequest(String code,
                                    String phoneNumberId,
                                    String wabaId,
                                    String businessId,
                                    String appId) {
}
