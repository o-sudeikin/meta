package com.telxira.smsportal.meta.expose;

import java.util.UUID;

public record UnreadConversationDTO(UUID accountId, UUID targetId) {}
