package com.telxira.smsportal.meta.core.model;

import com.telxira.smsportal.meta.core.vo.AccountId;
import com.telxira.smsportal.meta.core.vo.TargetId;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@IdClass(MetaMessageLastFetchTimeId.class)
@Getter
@NoArgsConstructor
public class MetaMessageLastFetchTime {
    @Id
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private UUID accountId;

    @Id
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private UUID targetId;

    @Setter
    private Instant lastFetchTime;

    private MetaMessageLastFetchTime(UUID accountId, UUID targetId) {
        this.accountId = accountId;
        this.targetId = targetId;
    }

    public static MetaMessageLastFetchTime of(AccountId accountId, TargetId targetId) {
        return new MetaMessageLastFetchTime(accountId.value(), targetId.value());
    }

    public void setNowAsFetchTime() {
        lastFetchTime = Instant.now();
    }
}
