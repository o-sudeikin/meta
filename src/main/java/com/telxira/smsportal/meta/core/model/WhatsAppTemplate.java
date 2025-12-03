package com.telxira.smsportal.meta.core.model;

import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.TemplateCategory;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.WhatsAppTemplateLanguageType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.UUID;

@Accessors(fluent = true, chain = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)
@Table(name = "meta_template")
@Entity
public class WhatsAppTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(unique = true)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private UUID externalId;

    @NotNull
    private String name;

    @Column(name = "meta_message_template_id")
    private String whatsAppMessageTemplateId;

    @NotNull
    @ManyToOne
    private MetaAccount account;

    @NotNull
    @Enumerated(EnumType.STRING)
    private WhatsAppTemplateLanguageType languageType;

    @NotNull
    @Enumerated(EnumType.STRING)
    private TemplateCategory category;

    private String status;

    public String businessAccountId() {
        return account.businessAccountId();
    }

    public WhatsAppTemplate updateCategory(TemplateCategory newCategory) {
        if (newCategory != null && !newCategory.equals(category)) {
            this.category = newCategory;
        }
        return this;
    }

    public WhatsAppTemplate updateStatus(String status) {
        this.status = status;
        return this;
    }
}
