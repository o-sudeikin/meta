package com.telxira.smsportal.meta.core.model;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
public class MetaMessageRate {

    @Id
    private Long messageId;

    private BigDecimal rate;

    @OneToOne
    @MapsId
    @JoinColumn(name = "message_id")
    private MetaMessage metaMessage;
}
