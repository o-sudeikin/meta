package com.telxira.smsportal.pricing.core.service;

import com.telxira.smsportal.pricing.core.model.MessageCategory;
import com.telxira.smsportal.pricing.core.model.PricingTierCategory;
import com.telxira.smsportal.pricing.core.model.invoice.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class InvoiceXlsxGenerator implements InvoiceFileGenerator {

    public static class SectionTotals {
        public long sectionCount = 0;
        public BigDecimal sectionCost = BigDecimal.ZERO;
        public long sumCount = 0;
        public BigDecimal sumCost = BigDecimal.ZERO;
    }

    @Override
    public Flux<ByteBuffer> generateInvoiceFile(InvoiceData invoiceData) {
        try {
            if (!(invoiceData instanceof InvoiceDetailedData detailedData)) {
                return Flux.error(new RuntimeException("Unsupported invoice data type"));
            }
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("WhatsApp Invoice");

            SectionTotals totals = new SectionTotals();
            createTitleBlock(sheet, invoiceData);
            CellStyle summaryTextStyle = createSummaryTextStyle(workbook);
            CellStyle summaryNumberStyle = createSummaryNumberStyle(workbook);
            int currentRow = 3;

            for (Map.Entry<String, InvoiceBusinessNumberData> businessNumberEntry
                    : detailedData.getBusinessPhoneNumbers().entrySet()) {
                String businessPhoneNumber = businessNumberEntry.getKey();
                InvoiceBusinessNumberData businessNumberData = businessNumberEntry.getValue();

                currentRow++;
                currentRow = createPhoneNumberRow(sheet, currentRow, businessPhoneNumber);
                currentRow = createTableHeader(sheet, currentRow, invoiceData.getInvoiceInfo().customerCurrency().name());

                for (Map.Entry<String, InvoiceCountryData> entry : businessNumberData.countries().entrySet()) {
                    String country = entry.getKey();
                    InvoiceCountryData data = entry.getValue();

                    currentRow = createDefaultDataBlock(sheet, currentRow, country,
                            totals, data.defaultCategoryData());
                    currentRow = createTiersDataBlock(sheet, currentRow, country,
                            totals, data.tierData());
                }
                createSummaryPhoneNumberRow(sheet, currentRow, totals, summaryTextStyle, summaryNumberStyle);
                totals.sectionCost = BigDecimal.ZERO;
                totals.sectionCount = 0L;
                currentRow++;
            }
            currentRow++;
            createSummaryRow(sheet, currentRow, totals, summaryTextStyle, summaryNumberStyle);

            for (int i = 0; i < 8; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            workbook.write(baos);
            workbook.close();
            return Flux.just(ByteBuffer.wrap(baos.toByteArray()));
        } catch (Exception e) {
            return Flux.error(new RuntimeException("Failed to generate Excel content", e));
        }
    }

    private void createTitleBlock(Sheet sheet, InvoiceData invoiceData) {
        CellStyle titleStyle = getTitleStyle(sheet);

        Row customerRow = sheet.createRow(0);
        Cell customerCell = customerRow.createCell(0);
        customerCell.setCellStyle(getCustomerStyle(sheet));
        customerCell.setCellValue("""
                Traffic Details #%s Customer: %s
                """.formatted(invoiceData.getInvoiceNumber(), invoiceData.getInvoiceInfo().customerName()));

        Row titleRow = sheet.createRow(1);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellStyle(titleStyle);
        titleCell.setCellValue("WhatsApp Message Service");
        sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 7));

        Row wabaRow = sheet.createRow(2);
        Cell wabaCell = wabaRow.createCell(0);
        wabaCell.setCellStyle(titleStyle);
        wabaCell.setCellValue(invoiceData.getInvoiceInfo().customerName()
                .concat(" ")
                .concat(invoiceData.getBusinessAccountId()));
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, 7));
    }

    private int createTableHeader(Sheet sheet, int currentRow, String currency) {
        Row headerRow = sheet.createRow(currentRow);
        String[] headers = {"destination", "msg type", "tiers", "rate [%s]".formatted(currency),
                "period from", "period to", "count", "value [%s]".formatted(currency)};

        CellStyle headerStyle = getHeaderStyle(sheet);

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        return ++currentRow;
    }

    private int createPhoneNumberRow(Sheet sheet, int currentRow, String businessPhoneNumber) {
        CellStyle phoneNumberStyle = createPhoneNumberStyle(sheet.getWorkbook());
        Row titleRow = sheet.createRow(currentRow);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue(businessPhoneNumber);
        titleCell.setCellStyle(phoneNumberStyle);
        sheet.addMergedRegion(new CellRangeAddress(currentRow, currentRow, 0, 7));
        return ++currentRow;
    }

    private int createDefaultDataBlock(Sheet sheet, int currentRow, String country,
                                       SectionTotals totals,
                                       Map<MessageCategory, List<InvoiceMessageCategoryData>> countryData) {
        for (Map.Entry<MessageCategory, List<InvoiceMessageCategoryData>> categoryEntry : countryData.entrySet()) {
            for (InvoiceMessageCategoryData messageData : categoryEntry.getValue()) {
                Row dataRow = sheet.createRow(currentRow);
                populateDataRow(dataRow, country,
                        categoryEntry.getKey().name().toLowerCase(), "N/A", messageData);
                totals.sectionCost = totals.sectionCost.add(messageData.cost());
                totals.sectionCount += messageData.count();
                totals.sumCost = totals.sumCost.add(messageData.cost());
                totals.sumCount += messageData.count();
                ++currentRow;
            }
        }
        return currentRow;
    }

    private int createTiersDataBlock(Sheet sheet, int currentRow, String country,
                                     SectionTotals totals,
                                     Map<PricingTierCategory, Map<String, List<InvoiceMessageCategoryData>>> countryData) {
        for (Map.Entry<PricingTierCategory, Map<String, List<InvoiceMessageCategoryData>>> tierEntry :
                countryData.entrySet()) {
            if (!tierEntry.getValue().isEmpty()) {
                for (Map.Entry<String, List<InvoiceMessageCategoryData>> tierDataEntry : tierEntry.getValue().entrySet()) {
                    for (InvoiceMessageCategoryData messageData : tierDataEntry.getValue()) {
                        Row dataRow = sheet.createRow(currentRow);
                        String msgType = tierEntry.getKey().name().toLowerCase();
                        populateDataRow(dataRow, country, msgType, tierDataEntry.getKey(), messageData);
                        totals.sectionCost = totals.sectionCost.add(messageData.cost());
                        totals.sectionCount += messageData.count();
                        totals.sumCost = totals.sumCost.add(messageData.cost());
                        totals.sumCount += messageData.count();
                        ++currentRow;
                    }
                }
                ++currentRow;
            }
        }
        return currentRow;
    }

    private void createSummaryPhoneNumberRow(Sheet sheet, int currentRow,
                                             SectionTotals totals,
                                             CellStyle summaryTextStyle,
                                             CellStyle summaryNumberStyle) {
        Row phoneSummaryRow = sheet.createRow(currentRow);
        Cell phoneSummaryCell = phoneSummaryRow.createCell(0);
        phoneSummaryCell.setCellValue("SUMMARY:");
        phoneSummaryCell.setCellStyle(summaryTextStyle);

        phoneSummaryCell = phoneSummaryRow.createCell(6);
        phoneSummaryCell.setCellValue(totals.sectionCount);
        phoneSummaryCell.setCellStyle(summaryNumberStyle);

        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setDecimalSeparator('.');
        DecimalFormat df = new DecimalFormat("0.0", symbols);
        phoneSummaryCell = phoneSummaryRow.createCell(7);
        phoneSummaryCell.setCellStyle(summaryNumberStyle);
        phoneSummaryCell.setCellValue(df.format(totals.sectionCost.doubleValue()));
    }

    private void createSummaryRow(Sheet sheet, int currentRow,
                                  SectionTotals totals,
                                  CellStyle summaryTextStyle, CellStyle summaryNumberStyle) {

        Row summaryRow = sheet.createRow(currentRow);
        Cell summaryCell = summaryRow.createCell(0);
        summaryCell.setCellValue("TOTAL WHATSAPP SUMMARY");
        summaryCell.setCellStyle(summaryTextStyle);
        sheet.addMergedRegion(new CellRangeAddress(currentRow, currentRow, 0, 5));

        summaryCell = summaryRow.createCell(6);
        summaryCell.setCellValue(totals.sumCount);
        summaryCell.setCellStyle(summaryNumberStyle);

        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setDecimalSeparator('.');
        DecimalFormat df = new DecimalFormat("0.0", symbols);
        summaryCell = summaryRow.createCell(7);
        summaryCell.setCellValue(df.format(totals.sumCost.doubleValue()));
        summaryCell.setCellStyle(summaryNumberStyle);
    }

    private void populateDataRow(Row row, String country, String msgType, String tier,
                                 InvoiceMessageCategoryData messageData) {
        row.createCell(0).setCellValue(country);
        row.createCell(1).setCellValue(msgType);
        row.createCell(2).setCellValue(tier);
        row.createCell(3).setCellValue(messageData.rate().doubleValue());
        row.createCell(4).setCellValue(messageData.from().format(DateTimeFormatter.ISO_DATE));
        row.createCell(5).setCellValue(messageData.to().format(DateTimeFormatter.ISO_DATE));
        row.createCell(6).setCellValue(messageData.count());
        row.createCell(7).setCellValue(messageData.cost().doubleValue());
    }

    private static CellStyle getTitleStyle(Sheet sheet) {
        CellStyle titleStyle = sheet.getWorkbook().createCellStyle();
        Font font = sheet.getWorkbook().createFont();
        font.setBold(true);
        titleStyle.setFont(font);
        titleStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        titleStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return titleStyle;
    }

    private static CellStyle getCustomerStyle(Sheet sheet) {
        CellStyle customerStyle = sheet.getWorkbook().createCellStyle();
        Font customerFont = sheet.getWorkbook().createFont();
        customerFont.setBold(true);
        customerStyle.setFont(customerFont);
        return customerStyle;
    }

    private static CellStyle getHeaderStyle(Sheet sheet) {
        CellStyle headerStyle = sheet.getWorkbook().createCellStyle();
        Font font = sheet.getWorkbook().createFont();
        font.setBold(true);
        headerStyle.setFont(font);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        return headerStyle;
    }

    private CellStyle createPhoneNumberStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private static CellStyle createSummaryTextStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private static CellStyle createSummaryNumberStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.RIGHT);
        return style;
    }

}
