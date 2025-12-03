package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaMediaMessage;
import com.telxira.smsportal.meta.core.usecase.ReceiveMessageUseCase.ChannelMediaReceiver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

import static com.telxira.smsportal.meta.core.model.ChannelType.INSTAGRAM;

@Slf4j
@RequiredArgsConstructor
public class InstagramMediaReceiver implements ChannelMediaReceiver {

    private final FromOriginUrlMediaReceiver fromOriginUrlMediaReceiver;

    @Override
    public ChannelType channel() {
        return INSTAGRAM;
    }

    @Override
    public Mono<MetaMessage> receiveMedia(MetaPhoneNumber phoneNumber, MetaMediaMessage message) {
        return fromOriginUrlMediaReceiver.receiveMediaFromOriginUrl(message);
    }
}
