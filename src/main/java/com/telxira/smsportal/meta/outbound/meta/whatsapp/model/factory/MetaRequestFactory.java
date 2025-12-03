package com.telxira.smsportal.meta.outbound.meta.whatsapp.model.factory;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.outbound.fileservice.FileResource;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.SessionCreationRequest;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMediaFile;

import java.nio.ByteBuffer;

public class MetaRequestFactory {

    public static WhatsAppMediaFile.CreateSession.Request prepareSessionCreationRequest(FileResource fileResource, MetaAccount account) {
        Long fileLength = fileResource.contentLength();
        String fileType = fileResource.contentType();
        return WhatsAppMediaFile.CreateSession.Request.builder()
                .accessToken(account.accessToken())
                .sessionCreationRequest(
                        SessionCreationRequest.builder()
                                .appId(account.metaAppId())
                                .fileLength(fileLength)
                                .fileType(fileType)
                                .build())
                .build();
    }

    public static WhatsAppMediaFile.CreateSession.Request prepareSessionCreationRequest(MetaAccount metaAccount, long fileLength, String contentType) {
        return WhatsAppMediaFile.CreateSession.Request.builder()
                .accessToken(metaAccount.accessToken())
                .sessionCreationRequest(
                        SessionCreationRequest.builder()
                                .appId(metaAccount.metaAppId())
                                .fileLength(fileLength)
                                .fileType(contentType)
                                .build())
                .build();
    }

    public static WhatsAppMediaFile.UploadFile.Request prepareUploadFileRequest(ByteBuffer content, String sessionId, MetaAccount account) {
        return WhatsAppMediaFile.UploadFile.Request.builder()
                .content(content)
                .uploadSessionId(sessionId)
                .accessToken(account.accessToken())
                .build();
    }
}
