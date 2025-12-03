package com.telxira.smsportal.meta.core;

import com.telxira.smsportal.meta.core.model.ChannelType;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class ChannelTypeConverter implements Converter<String, ChannelType> {
    @Override
    public ChannelType convert(String source) {
        return ChannelType.decode(source);
    }
}
