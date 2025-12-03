package com.telxira.smsportal.meta.outbound.meta.whatsapp;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumberException;
import com.telxira.smsportal.meta.core.model.WhatsAppPhoneNumber;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppPhoneNumberResponse;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

@Service
@RequiredArgsConstructor
public class WhatsAppPhoneNumberClient {

    private static final Map<String, String> FIELDS_PARAMETERS = Map.of(
            "fields", "id,display_phone_number,status,quality_rating,verified_name"
    );

    private final WhatsAppPhoneRestClient whatsAppPhoneRestClient;
    private final PhoneNumberMapper phoneNumberMapper;

    public List<WhatsAppPhoneNumber> getPhoneNumbers(String businessAccountId, MetaAccount metaAccount) {
        try {
            WhatsAppPhoneNumberResponse response = whatsAppPhoneRestClient.getPhoneNumbers(
                            businessAccountId,
                            metaAccount.accessToken(),
                            FIELDS_PARAMETERS.get("fields"))
                    .toFuture()
                    .get();

            return phoneNumberMapper.map(response);

        } catch (FeignException e) {
            if (e.status() == 400) {
                return List.of();
            }
            throw new MetaPhoneNumberException(businessAccountId, e);
        } catch (InterruptedException | ExecutionException e) {
            if (e.getMessage().contains("400 Bad Request")) {
                return List.of();
            }
            throw new MetaPhoneNumberException(businessAccountId, e);
        }
    }
}