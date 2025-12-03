package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.common.security.JwtClaimsExtractor;
import com.telxira.smsportal.meta.core.usecase.DeleteMessageUseCase;
import com.telxira.smsportal.meta.core.usecase.GetMessageHistoryUseCase;
import com.telxira.smsportal.meta.core.usecase.GetMessageHistoryWithCampaignUseCase;
import com.telxira.smsportal.meta.core.vo.AccountId;
import com.telxira.smsportal.meta.core.vo.TargetId;
import com.telxira.smsportal.meta.expose.MessageSearchCriteria;
import com.telxira.smsportal.meta.expose.MetaMessageHistoryDto;
import com.telxira.smsportal.meta.expose.MetaTargetCampaignedHistoryDto;
import com.telxira.smsportal.meta.expose.MetaTargetHistoryDto;
import com.telxira.smsportal.meta.inbound.event.MetaHistoryMessageFetchEvent;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.SortDefault;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.springframework.data.domain.Sort.Direction.DESC;
import static org.springframework.http.HttpStatus.NO_CONTENT;

@RequestMapping("/api/phone_number/{phoneNumberExternalId}/targets")
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
class MessageHistoryController {

    private final GetMessageHistoryUseCase historian;
    private final GetMessageHistoryWithCampaignUseCase historianWithCampaign;
    private final MetaMessageHistoryBuilder messageHistoryBuilder;
    private final DeleteMessageUseCase remover;
    private final ApplicationEventPublisher publisher;
    private final JwtClaimsExtractor jwtClaimsExtractor;

    @GetMapping
    public Mono<Page<MetaTargetHistoryDto>> findTargets(

            @PathVariable
            UUID phoneNumberExternalId,

            @ParameterObject
            @SortDefault(sort = "lastActivity", direction = DESC)
            Pageable pageable
    ) {
        return historian.findTargetsForAccount(phoneNumberExternalId, pageable)
                .map(page -> page.map(MetaTargetHistoryDto::from));
    }

    @GetMapping("/all")
    public Mono<List<MetaTargetHistoryDto>> findAllTargets(
            @PathVariable
            UUID phoneNumberExternalId
    ) {
        return historian.findAllTargetsForAccountOrderByLastActivityDesc(phoneNumberExternalId)
                .map(r -> r.stream()
                        .map(MetaTargetHistoryDto::from)
                        .collect(Collectors.toList()));
    }

    @GetMapping("/campaigned")
    @Operation(summary = "Retrieve targets with campaign info from account paged", responses = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true, description = "Success",
                    content = @Content(schema = @Schema(implementation = MetaTargetCampaignedHistoryDto.class))),
            @ApiResponse(responseCode = "404", description = "Something not found during request: phoneNumberExternalId, or within GRPC call"),
            @ApiResponse(responseCode = "500", description = "Internal server error during request")
    })
     public Mono<Page<MetaTargetCampaignedHistoryDto>> findCampaignedTargets(@PathVariable UUID phoneNumberExternalId, Pageable pageable) {
        return jwtClaimsExtractor.extractClaims()
                .flatMap(claims ->
                        historianWithCampaign.findTargetsWithCampaignInfoOrderedByLastActivityDesc(
                                UUID.fromString(claims.customerUUID()),
                                phoneNumberExternalId, pageable
                        ));
    }

    @Operation(summary = "Retrieve messages from account")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true)
    })
    @GetMapping("/{targetExternalId}/messages")
    public Mono<Page<MetaMessageHistoryDto>> findMessages(

            @Parameter(example = "00000000-0000-0000-0000-000000000000")
            @PathVariable
            UUID phoneNumberExternalId,

            @Parameter(example = "00000000-0000-0000-0000-000000000000")
            @PathVariable
            UUID targetExternalId,

            @ParameterObject
            MessageSearchCriteria criteria,

            @ParameterObject
            @SortDefault(sort = "createdAt", direction = DESC)
            Pageable pageable
    ) {
        publisher.publishEvent(MetaHistoryMessageFetchEvent.of(AccountId.of(phoneNumberExternalId), TargetId.of(targetExternalId)));
        return historian.findMessagesForTarget(phoneNumberExternalId, targetExternalId, criteria, pageable)
                .map(page -> page.map(messageHistoryBuilder::buildMessage));
    }

    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "No Content - Success", useReturnTypeSchema = true)
    })
    @Operation(summary = "Delete message")
    @ResponseStatus(NO_CONTENT)
    @DeleteMapping("/{targetExternalId}/messages/{messageExternalId}")
    public void deleteMessage(
            @Parameter(example = "00000000-0000-0000-0000-000000000000")
            @PathVariable
            UUID phoneNumberExternalId,

            @Parameter(example = "00000000-0000-0000-0000-000000000000")
            @PathVariable
            UUID targetExternalId,

            @Parameter(example = "00000000-0000-0000-0000-000000000000")
            @PathVariable
            UUID messageExternalId
    ) {
        remover.deleteMessage(phoneNumberExternalId, targetExternalId, messageExternalId);
    }
}
