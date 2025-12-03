package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.core.model.message.CampaignMessageStatistics;
import com.telxira.smsportal.meta.core.usecase.CountMessageStatusUseCase;
import com.telxira.smsportal.meta.core.usecase.GetMessageHistoryUseCase;
import com.telxira.smsportal.meta.core.usecase.SmsAndCampaignStatusesUseCase;
import com.telxira.smsportal.meta.expose.MessageCampaignStatusLogDto;
import com.telxira.smsportal.meta.expose.MetaMessageHistoryDto;
import com.telxira.smsportal.meta.outbound.rest.MetaMessageHistoryBuilder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.web.SortDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.springframework.data.domain.Sort.Direction.DESC;

@RestController
@RequestMapping("/api/campaigns/{campaignId}")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasRole('USER')")
public class CampaignsInfoController {

    private final CountMessageStatusUseCase countMessageStatusUseCase;
    private final GetMessageHistoryUseCase historyUseCase;
    private final MetaMessageHistoryBuilder messageHistoryBuilder;
    private final SmsAndCampaignStatusesUseCase smsAndCampaignStatusesUseCase;

    @Operation(summary = "Retrieve campaign statistics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true)
    })
    @GetMapping("/statistics")
    public Flux<CampaignMessageStatistics> retrieveCampaignStatistics(
            @PathVariable Long campaignId
    ) {
        return countMessageStatusUseCase.countByCampaignId(campaignId);
    }

    @Operation(summary = "Retrieve campaign logs")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true)
    })
    @GetMapping("/logs")
    public Mono<Slice<MetaMessageHistoryDto>> retrieveCampaignLogs(

            @PathVariable
            Long campaignId,

            @ParameterObject
            @SortDefault(sort = "createdAt", direction = DESC)
            Pageable pageable
    ) {
        return historyUseCase.findMessagesForCampaignId(campaignId, pageable)
                .map(page -> page.map(messageHistoryBuilder::buildMessage));
    }

    @Operation(summary = "Retrieve campaign logs with fallback sms")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", useReturnTypeSchema = true)
    })
    @GetMapping("/logs/fallback")
    public Mono<Slice<MessageCampaignStatusLogDto>> retrieveCampaignLogsWithFallback(@PathVariable Long campaignId,
                                                                                     @ParameterObject
                                                                                     @SortDefault(sort = "createdAt", direction = DESC)
                                                                                     Pageable pageable) {
        return historyUseCase.findMessagesForCampaignId(campaignId, pageable)
                .map(page -> smsAndCampaignStatusesUseCase.getSmsAndMetaCampaignStatusesLogs(campaignId, page));
    }

}
