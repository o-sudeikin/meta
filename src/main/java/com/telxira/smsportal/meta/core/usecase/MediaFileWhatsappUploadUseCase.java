package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.util.FileUtil;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.FileUploadClient;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMediaFile;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.factory.MetaRequestFactory;
import lombok.AllArgsConstructor;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.nio.ByteBuffer;

@Component
@AllArgsConstructor
public class MediaFileWhatsappUploadUseCase {

    private final FileUploadClient fileUploadClient;

    public Mono<String> upload(Mono<String> sessionIdMono, MetaAccount metaAccountMono, Mono<FilePart> filePartMono){
        return Mono.zip(sessionIdMono, FileUtil.convert(filePartMono))
                .map(tuple -> {
                    String sessionId = tuple.getT1();
                    ByteBuffer byteBuffer = tuple.getT2();
                    return MetaRequestFactory.prepareUploadFileRequest(byteBuffer, sessionId, metaAccountMono);
                })
                .flatMap(fileUploadClient::uploadFile)
                .map(WhatsAppMediaFile.UploadFile.Response::handle);
    }

}
