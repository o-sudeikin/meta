package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.WhatsAppClient;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMediaFile;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.factory.MetaRequestFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class OpenMediaFileWhatsappSessionUseCase {

    private final WhatsAppClient whatsAppClient;

    public Mono<String> openSession(long fileLengthKb, Mono<MediaType> mediaTypeMono, MetaAccount metaAccount) {
        return mediaTypeMono
                .flatMap(mediaType -> whatsAppClient.createSession(MetaRequestFactory.prepareSessionCreationRequest(metaAccount, fileLengthKb, mediaType.toString())))
                .map(WhatsAppMediaFile.CreateSession.Response::id);

    }

}
