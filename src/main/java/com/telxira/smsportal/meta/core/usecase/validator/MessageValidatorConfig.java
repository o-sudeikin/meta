package com.telxira.smsportal.meta.core.usecase.validator;

import com.telxira.smsportal.meta.core.usecase.validator.instagram.*;
import com.telxira.smsportal.meta.core.usecase.validator.messenger.*;
import com.telxira.smsportal.meta.core.usecase.validator.whatsapp.*;
import com.telxira.smsportal.meta.outbound.fileservice.RemoteFileDownloader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class MessageValidatorConfig {

    @Bean
    public WhatsAppDocumentMessageValidator whatsAppDocumentMessageValidator(
            RemoteFileDownloader remoteFileDownloader
    ) {
        return new WhatsAppDocumentMessageValidator(remoteFileDownloader);
    }

    @Bean
    public WhatsAppImageMessageValidator whatsAppImageMessageValidator(
            RemoteFileDownloader remoteFileDownloader
    ) {
        return new WhatsAppImageMessageValidator(remoteFileDownloader);
    }

    @Bean
    public WhatsAppInteractiveMessageValidator whatsAppInteractiveMessageValidator() {
        return new WhatsAppInteractiveMessageValidator();
    }

    @Bean
    public WhatsAppLocationMessageValidator whatsAppLocationMessageValidator() {
        return new WhatsAppLocationMessageValidator();
    }

    @Bean
    public WhatsAppTextMessageValidator whatsAppTextMessageValidator() {
        return new WhatsAppTextMessageValidator();
    }

    @Bean
    public WhatsAppVideoMessageValidator whatsAppVideoMessageValidator(
            RemoteFileDownloader remoteFileDownloader
    ) {
        return new WhatsAppVideoMessageValidator(remoteFileDownloader);
    }

    @Bean
    public WhatsAppTemplateMessageValidator whatsAppTemplateMessageValidator() {
        return new WhatsAppTemplateMessageValidator();
    }

    @Bean
    public MessengerDocumentMessageValidator messengerDocumentMessageValidator(
            RemoteFileDownloader remoteFileDownloader
    ) {
        return new MessengerDocumentMessageValidator(remoteFileDownloader);
    }

    @Bean
    public MessengerImageMessageValidator messengerImageMessageValidator(
            RemoteFileDownloader remoteFileDownloader
    ) {
        return new MessengerImageMessageValidator(remoteFileDownloader);
    }

    @Bean
    public MessengerInteractiveMessageValidator messengerInteractiveMessageValidator() {
        return new MessengerInteractiveMessageValidator();
    }

    @Bean
    public MessengerLocationMessageValidator messengerLocationMessageValidator() {
        return new MessengerLocationMessageValidator();
    }

    @Bean
    public MessengerTextMessageValidator messengerTextMessageValidator() {
        return new MessengerTextMessageValidator();
    }

    @Bean
    public MessengerVideoMessageValidator messengerVideoMessageValidator(
            RemoteFileDownloader remoteFileDownloader
    ) {
        return new MessengerVideoMessageValidator(remoteFileDownloader);
    }

    @Bean
    public MessengerTemplateMessageValidator messengerTemplateMessageValidator() {
        return new MessengerTemplateMessageValidator();
    }

    @Bean
    public InstagramDocumentMessageValidator instagramDocumentMessageValidator(
            RemoteFileDownloader remoteFileDownloader
    ) {
        return new InstagramDocumentMessageValidator(remoteFileDownloader);
    }

    @Bean
    public InstagramImageMessageValidator instagramImageMessageValidator(
            RemoteFileDownloader remoteFileDownloader
    ) {
        return new InstagramImageMessageValidator(remoteFileDownloader);
    }

    @Bean
    public InstagramInteractiveMessageValidator instagramInteractiveMessageValidator() {
        return new InstagramInteractiveMessageValidator();
    }

    @Bean
    public InstagramLocationMessageValidator instagramLocationMessageValidator() {
        return new InstagramLocationMessageValidator();
    }

    @Bean
    public InstagramTextMessageValidator instagramTextMessageValidator() {
        return new InstagramTextMessageValidator();
    }

    @Bean
    public InstagramVideoMessageValidator instagramVideoMessageValidator(
            RemoteFileDownloader remoteFileDownloader
    ) {
        return new InstagramVideoMessageValidator(remoteFileDownloader);
    }

    @Bean
    public InstagramTemplateMessageValidator instagramTemplateMessageValidator() {
        return new InstagramTemplateMessageValidator();
    }

}
