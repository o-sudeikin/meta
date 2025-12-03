package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.WhatsAppTemplate;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.WhatsAppTemplateLanguageType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WhatsAppTemplateRepository extends JpaRepository<WhatsAppTemplate, Long> {

    Optional<WhatsAppTemplate> findByExternalId(UUID externalId);

    List<WhatsAppTemplate> findByAccountId(long accountId);

    Optional<WhatsAppTemplate> findByNameAndAccountBusinessAccountId(String name, String businessAccountId);

    Optional<WhatsAppTemplate> findByNameAndLanguageTypeAndAccountBusinessAccountId(String name, WhatsAppTemplateLanguageType languageType, String businessAccountId);

    Optional<WhatsAppTemplate> findByNameAndWhatsAppMessageTemplateId(String name, String whatsAppMessageTemplateId);
}
