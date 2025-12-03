package com.telxira.smsportal.meta.expose;

import com.telxira.smsportal.meta.core.model.message.MessageType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@Getter
@AllArgsConstructor
@NoArgsConstructor
public abstract class TypedMessagePayload {
    private MessageType type;
}
