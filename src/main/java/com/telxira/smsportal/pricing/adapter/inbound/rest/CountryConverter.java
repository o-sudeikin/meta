package com.telxira.smsportal.pricing.adapter.inbound.rest;

import com.telxira.smsportal.pricing.core.model.Country;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
class CountryConverter implements Converter<String, Country> {

    @Override
    public Country convert(String source) {
        return new Country(Integer.parseInt(source));
    }
}
