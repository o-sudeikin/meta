package com.telxira.smsportal.pricing.core.service.pdfgeneration;

import com.telxira.smsportal.pricing.core.model.invoice.InvoiceData;
import com.telxira.smsportal.pricing.core.model.invoice.InvoiceDataMessage;
import com.telxira.smsportal.pricing.core.model.invoice.InvoiceDetailedData;
import com.telxira.smsportal.pricing.core.model.invoice.InvoiceSummarizedData;
import com.telxira.smsportal.pricing.core.service.InvoiceFileGenerator;
import org.apache.commons.lang3.StringUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.time.LocalDate;

import static com.telxira.smsportal.pricing.core.service.pdfgeneration.InvoiceVariables.*;

@Component
public class InvoicePdfGenerator implements InvoiceFileGenerator {

    private static final float offset = 10;
    private static final float DETAILS_TOP_LINE = 500f;
    private static final float MARGIN = 30;
    private static final float TOP_LINE_HEIGHT = 740f;
    private float A4_X_END;
    private float A4_Y;
    private PDDocument document;
    private PDPageContentStream stream;
    private PDType0Font font;

    private PdfDrawingUtils drawer;

    private void initDrawer() {
        this.drawer = new PdfDrawingUtils(stream, font);
    }

    @Override
    public Flux<ByteBuffer> generateInvoiceFile(InvoiceData invoiceData) {

        try {
            if (!(invoiceData instanceof InvoiceSummarizedData invoiceSummarizedData)) {
                return Flux.error(new RuntimeException("Unsupported invoice data type"));
            }
            createInvoiceTemplate();
            fillDocumentData(invoiceSummarizedData);
            return closeStreamAndDocument();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void createInvoiceTemplate() throws IOException {
        PDPage page = new PDPage(PDRectangle.A4);
        this.document = new PDDocument();
        this.document.addPage(page);
        this.stream = new PDPageContentStream(document, page);
        this.A4_X_END = page.getMediaBox().getWidth();
        this.A4_Y = page.getMediaBox().getHeight();
        Resource fontResource = getFont();
        font = PDType0Font.load(document, fontResource.getFile());

        initDrawer();
    }

    private Flux<ByteBuffer> closeStreamAndDocument() throws IOException {
        stream.close();
        ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        document.save(baos);
        document.close();
        return Flux.just(ByteBuffer.wrap(baos.toByteArray()));
    }

    private void fillDocumentData(InvoiceSummarizedData data) throws IOException {
        fillHeader(data.getInvoiceInfo(), data.getInvoiceNumber());
        fillUnderLogoSellerAddressAndVatId(data.getInvoiceInfo());
        fillTopSummaryTable(data.getInvoiceInfo(), data.getGrossAmount());
        fillCustomerAddressAndVat(data.getInvoiceInfo());
        fillCustomerDeliveryAddress(data.getInvoiceInfo());
        fillDetailedTableHeaders(data.getInvoiceInfo());
        float pos = fillRowsInDetailedTable(data);
        pos = fillSummaryTable(data, pos);
        fillDueDateSection(data.getInvoiceInfo(), pos);
        fillFooter(data.getInvoiceInfo());
    }

    private void fillHeader(InvoiceDataMessage data, String invoiceNumber) throws IOException {
        PDImageXObject logo = PDImageXObject.createFromByteArray(document, data.resellerBrandingData().logo(), "logo");
        Double scale = data.resellerBrandingData().invoiceLogoScale();
        float logoWidth = (float) (logo.getWidth() * scale);
        float logoHeight = (float) (logo.getHeight() * scale);

        float xLogo = data.resellerBrandingData().logoOnRight()
                ? A4_X_END - logoWidth - MARGIN
                : MARGIN;
        float yLogo = A4_Y - logoHeight - MARGIN - 15;

        stream.drawImage(logo, xLogo, yLogo, logoWidth, logoHeight);

        float nameX = data.resellerBrandingData().logoOnRight() ? MARGIN : 320;
        drawer.drawText(INVOICE_TEXT, nameX, 749, 24,
                Color.decode(data.resellerBrandingData().invoiceFontSecondaryColor()));

        drawer.drawText("#" + invoiceNumber, nameX + 130, 749, 12,
                Color.decode(data.resellerBrandingData().invoiceFontSecondaryColor()));

        drawer.drawLine(MARGIN, TOP_LINE_HEIGHT, A4_X_END - MARGIN, TOP_LINE_HEIGHT, 2,
                Color.decode(data.resellerBrandingData().invoiceFontSecondaryColor()));
    }

    private void fillUnderLogoSellerAddressAndVatId(InvoiceDataMessage data) throws IOException {
        Color mainColor = Color.decode(data.resellerBrandingData().invoiceFontMainColor());

        float x = MARGIN + 2;
        float y = 730;

        drawer.drawText(data.companyName(), x, y, 9, mainColor);

        y -= 12;
        for (String addressLine : data.companyAddressLines()) {
            drawer.drawText(addressLine.trim(), x, y, 9, mainColor);
            y -= 12;
        }

        drawer.drawText(data.companyCityCodeCountyLine(), x, y, 9, mainColor);
        y -= 12;

        if (data.companyVatNumber() != null) {
            drawer.drawText(VAT_ID + data.companyVatNumber(), x, y, 9, mainColor);
        }
    }

    private void fillTopSummaryTable(InvoiceDataMessage data, BigDecimal value) throws IOException {
        float priceTableX = 200f;
        float priceTableHeight = 50f;
        float priceTableY = TOP_LINE_HEIGHT - priceTableHeight;
        float tableWidth = A4_X_END - MARGIN - priceTableX;
        float cellWidth = tableWidth / 3f;

        Color borderColor = Color.decode(data.resellerBrandingData().invoiceFontSecondaryColor());
        Color bgColor = Color.decode(data.resellerBrandingData().invoiceBackgroundColor());
        Color fontColor = Color.decode(data.resellerBrandingData().invoiceFontMainColor());

        stream.setStrokingColor(borderColor);
        stream.setLineWidth(0.8f);
        stream.addRect(priceTableX, priceTableY, tableWidth, priceTableHeight);
        stream.stroke();

        for (int i = 1; i < 3; i++) {
            float x = priceTableX + cellWidth * i;
            stream.addRect(x, priceTableY, cellWidth, priceTableHeight);
            stream.stroke();
        }

        stream.setNonStrokingColor(bgColor);
        stream.addRect(priceTableX + cellWidth, priceTableY, cellWidth, priceTableHeight - 1f);
        stream.fill();

        drawer.drawText(INVOICE_DATE,
                priceTableX + (cellWidth - drawer.textWidth(INVOICE_DATE, 8)) / 2,
                730, 8, fontColor);

        drawer.drawText(VALUE,
                priceTableX + cellWidth + (cellWidth - drawer.textWidth(VALUE, 8)) / 2,
                730, 8, fontColor);

        drawer.drawText(SALE_DATE,
                priceTableX + 2 * cellWidth + (cellWidth - drawer.textWidth(SALE_DATE, 8)) / 2,
                730, 8, fontColor);

        //values
        drawer.drawText(String.valueOf(LocalDate.now()),
                priceTableX + (cellWidth - drawer.textWidth(String.valueOf(LocalDate.now()), 10)) / 2,
                700, 10, fontColor);

        drawer.drawText(data.customerCurrency() + " " + value,
                priceTableX + cellWidth + (cellWidth - drawer.textWidth(data.customerCurrency() + " " + value, 15)) / 2,
                700, 15, fontColor);

        drawer.drawText(String.valueOf(data.to()),
                priceTableX + 2 * cellWidth + (cellWidth - drawer.textWidth(String.valueOf(data.to()), 10)) / 2,
                700, 10, fontColor);
    }


    private void fillCustomerAddressAndVat(InvoiceDataMessage data) throws IOException {
        float startX = MARGIN;
        float startY = 630;

        stream.beginText();
        stream.newLineAtOffset(startX, startY);
        stream.setFont(font, 8);
        stream.setLeading(12 * 1.2f);
        stream.showText(CUSTOMER);
        stream.newLine();

        if (StringUtils.isNotEmpty(data.customerInfo())) {
            stream.showText(data.customerInfo());
            stream.newLine();
        }

        stream.newLine();

        stream.setFont(font, 9);
        stream.setLeading(9 * 1.2f);
        stream.showText(data.customerName());
        stream.newLine();

        renderAddressData(
                data.address(),
                data.postalCode(),
                data.city(),
                data.region(),
                data.country()
        );

        if (data.customerVatNumber() != null) {
            stream.showText(VAT_ID + data.customerVatNumber());
        }
        stream.endText();
    }


    private void fillCustomerDeliveryAddress(InvoiceDataMessage data) throws IOException {
        float startX = MARGIN + 360;
        float startY = 630;

        stream.beginText();
        stream.newLineAtOffset(startX, startY);
        stream.setFont(font, 8);
        stream.setLeading(12 * 1.2f);
        stream.showText(CUSTOMER_INVOICE_ADDRESS);
        stream.newLine();

        stream.setFont(font, 9);
        stream.setLeading(9 * 1.2f);
        stream.showText(data.customerName());
        stream.newLine();

        renderAddressData(
                data.addressDelivery(),
                data.postalCodeDelivery(),
                data.cityDelivery(),
                data.regionDelivery(),
                data.countryDelivery()
        );

        stream.endText();
    }


    private void renderAddressData(String address, String postalCode, String city, String region, String country) throws IOException {
        if (StringUtils.isNotEmpty(address)) {
            for (String line : address.split("\n")) {
                stream.showText(line.trim());
                stream.newLine();
            }
        }

        String cityLine = (postalCode != null ? postalCode : "") + " " + (city != null ? city : "");
        if (!cityLine.trim().isEmpty()) {
            stream.showText(cityLine.trim());
            stream.newLine();
        }

        if (StringUtils.isNotEmpty(region)) {
            stream.showText(region);
            stream.newLine();
        }

        if (StringUtils.isNotEmpty(country)) {
            stream.showText(country);
            stream.newLine();
        }
    }

    private void fillDetailedTableHeaders(InvoiceDataMessage data) throws IOException {
        Color headerColor = Color.decode(data.resellerBrandingData().invoiceFontSecondaryColor());

        drawer.drawLine(MARGIN, DETAILS_TOP_LINE, A4_X_END - MARGIN, DETAILS_TOP_LINE, 1f, headerColor);

        drawer.drawText(DESCRIPTION, MARGIN + 2, DETAILS_TOP_LINE + 4, 10, headerColor);
        drawer.drawText(VALUE, MARGIN + 295, DETAILS_TOP_LINE + 4, 10, headerColor);

        if (data.customerVatRate().compareTo(BigDecimal.ZERO) > 0) {
            drawer.drawText(TAX, MARGIN + 350, DETAILS_TOP_LINE + 4, 10, headerColor);
            drawer.drawText(TAX_RATE, MARGIN + 420, DETAILS_TOP_LINE + 4, 10, headerColor);
        }

        drawer.drawText(
                SUBTOTAL,
                A4_X_END - MARGIN - drawer.textWidth(SUBTOTAL, 10),
                DETAILS_TOP_LINE + 4,
                10,
                headerColor
        );
    }


    private float fillRowsInDetailedTable(InvoiceSummarizedData data) throws IOException {
        float pos = DETAILS_TOP_LINE - 10;
        int i = 1;

        drawer.drawText(
                "#" + i++,
                MARGIN + 2,
                pos,
                8,
                Color.decode(data.getInvoiceInfo().resellerBrandingData().invoiceItemsHashColor())
        );

        drawer.drawText(
                "WhatsApp Messages Service",
                MARGIN + 14,
                pos,
                8,
                Color.decode(data.getInvoiceInfo().resellerBrandingData().invoiceFontMainColor())
        );

        String net = data.getNetAmount() + " " + data.getInvoiceInfo().customerCurrency();
        drawer.drawText(
                net,
                MARGIN + 320 - drawer.textWidth(net, 8),
                pos,
                8,
                Color.decode(data.getInvoiceInfo().resellerBrandingData().invoiceFontMainColor())
        );

        if (data.getInvoiceInfo().customerVatRate().compareTo(BigDecimal.ZERO) > 0) {
            String tax = data.getTaxAmount() + " " + data.getInvoiceInfo().customerCurrency();
            drawer.drawText(tax, MARGIN + 350, pos, 8, Color.BLACK);

            drawer.drawText(data.getInvoiceInfo().customerVatRate() + " %", MARGIN + 420, pos, 8, Color.BLACK);

            String gross = data.getGrossAmount() + " " + data.getInvoiceInfo().customerCurrency();
            drawer.drawText(
                    gross,
                    A4_X_END - MARGIN - drawer.textWidth(gross, 8),
                    pos,
                    8,
                    Color.BLACK
            );
        } else {
            String gross = data.getGrossAmount() + " " + data.getInvoiceInfo().customerCurrency();
            drawer.drawText(
                    gross,
                    A4_X_END - MARGIN - drawer.textWidth(gross, 8),
                    pos,
                    8,
                    Color.BLACK
            );
        }

        return pos - 5 * offset;
    }

    private float fillSummaryTable(InvoiceSummarizedData data, float pos) throws IOException {
        Color borderColor = Color.decode(data.getInvoiceInfo().resellerBrandingData().invoiceFontSecondaryColor());

        String gross = data.getGrossAmount() + " " + data.getInvoiceInfo().customerCurrency();

        drawer.drawText(TOTAL, MARGIN + 230, pos, 9, Color.BLACK);

        if (data.getInvoiceInfo().customerVatRate().compareTo(BigDecimal.ZERO) > 0) {
            drawer.drawText(data.getNetAmount() + " " + data.getInvoiceInfo().customerCurrency(), MARGIN + 280, pos, 9, Color.BLACK);
            drawer.drawText(data.getTaxAmount() + " " + data.getInvoiceInfo().customerCurrency(), MARGIN + 350, pos, 9, Color.BLACK);
        }

        drawer.drawText(gross, A4_X_END - MARGIN - drawer.textWidth(gross, 9), pos, 9, Color.BLACK);

        drawer.drawLine(MARGIN, pos - 2, A4_X_END - MARGIN, pos - 2, .5f, borderColor);

        pos -= 1.2f * offset;

        if (data.getInvoiceInfo().customerVatRate().compareTo(BigDecimal.ZERO) > 0) {
            drawer.drawText(INCL, MARGIN + 230, pos, 8, Color.BLACK);
            drawer.drawText(data.getNetAmount() + " " + data.getInvoiceInfo().customerCurrency(), MARGIN + 280, pos, 8, Color.BLACK);
            drawer.drawText(data.getTaxAmount() + " " + data.getInvoiceInfo().customerCurrency(), MARGIN + 350, pos, 8, Color.BLACK);
            drawer.drawText(data.getInvoiceInfo().customerVatRate() + "%", MARGIN + 420, pos, 8, Color.BLACK);
            drawer.drawText(gross, A4_X_END - MARGIN - drawer.textWidth(gross, 8), pos, 8, Color.BLACK);
            pos -= 1.2f * offset;
        }

        return pos - 2 * offset;
    }


    private void fillDueDateSection(InvoiceDataMessage data, float pos) throws IOException {
        String dueDate = DUE_DATE + LocalDate.now().plusDays(data.customerPaymentTerms());
        drawer.drawText(dueDate, MARGIN + 5, pos, 10,
                Color.decode(data.resellerBrandingData().invoiceFontMainColor()));

        drawer.drawText(
                NOTIFICATION_TEXT,
                MARGIN + 5, pos - 15, 7,
                Color.decode(data.resellerBrandingData().invoiceFontMainColor())
        );
    }

    private void fillFooter(InvoiceDataMessage data) throws IOException {
        Color secondary = Color.decode(data.resellerBrandingData().invoiceFontSecondaryColor());
        Color mainColor = Color.decode(data.resellerBrandingData().invoiceFontMainColor());
        Color thankYouColor = Color.decode(data.resellerBrandingData().invoiceThankYouColor());

        float bottomLineHeight = 120f;

        drawer.drawLine(MARGIN, bottomLineHeight, A4_X_END - MARGIN, bottomLineHeight, 1.2f, secondary);

        drawer.drawText(WIRE_INSTRUCTIONS, MARGIN + 2, 105, 10, secondary);

        java.util.List<String> leftColumn = java.util.List.of(BENEFICIARY, BANK_NAME, ADDRESS, IBAN, SWIFT);
        drawer.drawTextBlock(leftColumn, MARGIN + 2, 95, 8, mainColor, 10 * 1.2f);


        java.util.List<String> rightColumn = java.util.List.of(
                data.footerData().beneficiary(),
                data.footerData().bankName(),
                data.footerData().bankAccountAddress(),
                data.footerData().iban(),
                data.footerData().swift()
        );
        drawer.drawTextBlock(rightColumn, MARGIN + 110, 95, 8, mainColor, 10 * 1.2f);

        drawer.drawText(WARNING_TEXT, MARGIN + 2, 20, 7, mainColor);

        drawer.drawText(
                THANK_YOU_TEXT,
                A4_X_END - MARGIN - drawer.textWidth(THANK_YOU_TEXT, 25),
                55,
                25,
                thankYouColor
        );
    }

    private final DefaultResourceLoader loader = new DefaultResourceLoader();

    public Resource getFont() {
        return loader.getResource("classpath:static/fonts/Roboto-Regular.ttf");
    }
}
