package com.telxira.smsportal.meta.core.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MetaMessageLastFetchTimeId {
    private UUID accountId;
    private UUID targetId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MetaMessageLastFetchTimeId that = (MetaMessageLastFetchTimeId) o;
        return Objects.equals(accountId, that.accountId) && Objects.equals(targetId, that.targetId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(accountId, targetId);
    }
}
