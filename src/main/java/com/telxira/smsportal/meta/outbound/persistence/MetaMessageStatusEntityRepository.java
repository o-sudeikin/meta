package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.message.MetaMessageStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MetaMessageStatusEntityRepository extends JpaRepository<MetaMessageStatus, Long> {

    List<MetaMessageStatus> findAllByMessageId(Long messageId);
}
