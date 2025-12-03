package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.NoSuchElementException;

@Component
@RequiredArgsConstructor
@Slf4j
public class UploadFileToMetaCloudUseCase {

    private final OpenMediaFileWhatsappSessionUseCase openMediaFileWhatsappSessionUseCase;
    private final MediaFileWhatsappUploadUseCase mediaFileWhatsappUploadUseCase;
    private final MetaAccountRepository metaAccountRepository;

    public Mono<String> uploadFiles(Mono<FilePart> filePartMono, long fileLengthKb, String businessAccountId) {
        MetaAccount metaAccount = metaAccountRepository.findByBusinessAccountId(businessAccountId).orElseThrow(() -> new NoSuchElementException("Meta account not found"));
        Mono<MediaType> mediaTypeMono = filePartMono.mapNotNull(fp -> fp.headers().getContentType());
        Mono<String> sessionIdMono = openMediaFileWhatsappSessionUseCase.openSession(fileLengthKb, mediaTypeMono, metaAccount);
        return mediaFileWhatsappUploadUseCase.upload(sessionIdMono, metaAccount, filePartMono);
    }
}
