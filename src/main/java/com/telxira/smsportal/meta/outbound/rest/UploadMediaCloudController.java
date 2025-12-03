package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.common.security.MetaAccountSecurityValidator;
import com.telxira.smsportal.common.security.annotations.CheckAccountAccess;
import com.telxira.smsportal.meta.core.usecase.UploadFileToMetaCloudUseCase;
import com.telxira.smsportal.meta.expose.FileIdDto;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@RestController
@RequiredArgsConstructor
@Slf4j
public class UploadMediaCloudController {

    private final UploadFileToMetaCloudUseCase uploadFileToMetaCloudUseCase;

    @Operation(summary = "Uploading media file")
    @PreAuthorize("hasAnyRole('USER')")
    @CheckAccountAccess(validator = MetaAccountSecurityValidator.class)
    @PostMapping("/api/{businessAccountId}/upload/media")
    Mono<ResponseEntity<FileIdDto>> uploadMedia(
            @RequestPart("files") Mono<FilePart> filePartMono,
            @PathVariable String businessAccountId,
            @RequestHeader("Content-Length") long contentLength
    ) {
        return uploadFileToMetaCloudUseCase.uploadFiles(filePartMono, contentLength >> 10, businessAccountId)
                .publishOn(Schedulers.boundedElastic())
                .map(fileId -> ResponseEntity.ok(new FileIdDto(fileId)));
    }
}
