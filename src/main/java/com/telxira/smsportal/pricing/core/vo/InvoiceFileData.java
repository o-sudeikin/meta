package com.telxira.smsportal.pricing.core.vo;

public record InvoiceFileData(
        Metadata metadata,
        byte[] content
) {
    public record Metadata(
            String filename,
            String extension,
            long fileSize
    ) {

    }
}
