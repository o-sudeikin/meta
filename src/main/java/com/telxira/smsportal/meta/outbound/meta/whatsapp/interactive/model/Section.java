package com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record Section(
        @JsonProperty("title")
        String title,
        @JsonProperty("product_items")
        List<Product> products,
        @JsonProperty("rows")
        List<Row> rows
) {
    // empty by design
}
