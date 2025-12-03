package com.telxira.smsportal.pricing.adapter.inbound.invoicing;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.expose.typed.template.parameter.ISOCurrencyCodes;
import com.telxira.smsportal.pricing.core.model.invoice.*;
import com.telxira.smsportal.pricing.core.port.outbound.InvoiceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceTest {

    @Mock
    private S3Service s3Service;

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private InvoiceDynamicQueryBuilder invoiceDynamicQueryBuilder;

    @InjectMocks
    private InvoiceService invoiceService;

    private MetaAccount testMetaAccount;
    private Invoice testInvoice;
    private String testBusinessAccountId = "test-business-account-123";
    private final UUID customerUuid = UUID.fromString("908100ef-4257-4d45-97b8-9647c97574a7");

    @BeforeEach
    void setUp() {
        testMetaAccount = MetaAccount.builder()
                .businessAccountId(testBusinessAccountId)
                .name("Test Company")
                .build();

        testInvoice = new Invoice();
        testInvoice.setInvoiceNumber("test-invoice-123");
        testInvoice.setBusinessAccountId(testBusinessAccountId);
        testInvoice.setCustomerName("Test Company");
        testInvoice.setAmount(BigDecimal.ONE);
        testInvoice.setCurrency(ISOCurrencyCodes.AMD);
        testInvoice.setStatus(InvoiceStatus.PAID);
        testInvoice.setPdfUrl("pdf-key");
        testInvoice.setExcelUrl("excel-key");
    }

    @Test
    void getListInvoicesShouldReturnInvoicesList() {
        Page<Invoice> expectedInvoicesPage = new PageImpl<>(Arrays.asList(testInvoice));
        Pageable pageable = PageRequest.of(0, 10);

        when(invoiceDynamicQueryBuilder.findAllWithFilter(Map.of(), pageable, testBusinessAccountId))
                .thenReturn(expectedInvoicesPage);

        Page<Invoice> result = invoiceService.getListInvoices(Map.of(), pageable, testBusinessAccountId);

        assertThat(result).isEqualTo(expectedInvoicesPage);
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0)).isEqualTo(testInvoice);

        verify(invoiceDynamicQueryBuilder).findAllWithFilter(Map.of(), pageable, testBusinessAccountId);
    }

    @Test
    void createInvoiceTest_shouldCreateInvoiceAndUploadFiles() {
        Flux<ByteBuffer> pdfContent = Flux.just(ByteBuffer.wrap("pdf content".getBytes()));
        Flux<ByteBuffer> excelContent = Flux.just(ByteBuffer.wrap("excel content".getBytes()));
        List<InvoiceData> invoiceData = prepareInvoiceData();

        Map<InvoiceDataType, Flux<ByteBuffer>> contentMap = Map.of(
                InvoiceDataType.SUMMARIZED, pdfContent,
                InvoiceDataType.DETAILED, excelContent
        );

        when(s3Service.generateKey(testBusinessAccountId, ".pdf")).thenReturn("pdf-key");
        when(s3Service.generateKey(testBusinessAccountId, ".xlsx")).thenReturn("excel-key");
        when(invoiceRepository.save(any(Invoice.class))).thenReturn(testInvoice);
        when(s3Service.uploadInvoicesPairFiles(anyString(), anyString(), anyString(),
                any(Flux.class), any(Flux.class))).thenReturn(Mono.just(new Object()));

        invoiceService.createInvoice(new InvoiceDataMessage(
                        "Test Company Ltd", "VAT123456",
                        List.of("123 Test Street", "Test City"), "12345", true,
                        UUID.fromString("11111111-2222-3333-4444-555555555555"), 1,
                        "Test Customer Name", "VATNUMBER789",
                        "Additional Info", 2, LocalDate.now(),
                        BigDecimal.valueOf(99.99), "EN", "Billing Street 1", "54321",
                        "Billing City", "Test Region", "Test Country",
                        "Shipping Address 1", "98765", "Shipping City",
                        "Shipping Region", "Shipping Country", true, ISOCurrencyCodes.EUR,
                        LocalDate.now(), LocalDate.now().plusDays(30), 15,
                        new InvoiceDataMessageFooterData("", "", "", "", ""),
                        new ResellerBrandingDataMessage(true, 0.0, "",
                                "", "", "", "",
                                "", "", "", "",
                                new byte[]{})),
                testMetaAccount, invoiceData, testInvoice.getInvoiceNumber(), contentMap);

        verify(s3Service).generateKey(testBusinessAccountId, ".pdf");
        verify(s3Service).generateKey(testBusinessAccountId, ".xlsx");
        verify(invoiceRepository, times(2)).save(any(Invoice.class));
        verify(s3Service).uploadInvoicesPairFiles(eq(testInvoice.getInvoiceNumber()), eq("pdf-key"),
                eq("excel-key"), eq(pdfContent), eq(excelContent));
    }


    @Test
    void downloadFileShouldReturnPdfFileWhenInvoiceExistsAndFileTypeIsPdf() {
        String invoiceId = "test-invoice-123";
        ResponseEntity<Flux<ByteBuffer>> expectedResponse = ResponseEntity.ok(
                Flux.just(ByteBuffer.wrap("pdf content".getBytes())));

        when(invoiceRepository.findById(invoiceId)).thenReturn(Optional.of(testInvoice));
        when(s3Service.downloadInvoice("pdf-key")).thenReturn(Mono.just(expectedResponse));
        Mono<ResponseEntity<Flux<ByteBuffer>>> result = invoiceService.downloadFile(".pdf", invoiceId);

        StepVerifier.create(result).expectNext(expectedResponse).verifyComplete();
        verify(invoiceRepository).findById(invoiceId);
        verify(s3Service).downloadInvoice("pdf-key");
    }

    @Test
    void downloadFileShouldReturnExcelFileWhenInvoiceExistsAndFileTypeIsExcel() {
        String invoiceId = "test-invoice-123";
        ResponseEntity<Flux<ByteBuffer>> expectedResponse = ResponseEntity.ok(
                Flux.just(ByteBuffer.wrap("excel content".getBytes())));

        when(invoiceRepository.findById(invoiceId)).thenReturn(Optional.of(testInvoice));
        when(s3Service.downloadInvoice("excel-key")).thenReturn(Mono.just(expectedResponse));

        Mono<ResponseEntity<Flux<ByteBuffer>>> result = invoiceService.downloadFile("excel", invoiceId);
        StepVerifier.create(result).expectNext(expectedResponse).verifyComplete();
        verify(invoiceRepository).findById(invoiceId);
        verify(s3Service).downloadInvoice("excel-key");
    }

    @Test
    void downloadFileShouldReturnErrorWhenInvoiceNotFound() {
        String invoiceId = "non-existent-invoice";
        when(invoiceRepository.findById(invoiceId)).thenReturn(Optional.empty());
        Mono<ResponseEntity<Flux<ByteBuffer>>> result = invoiceService.downloadFile("pdf", invoiceId);
        StepVerifier.create(result).expectError(Exception.class).verify();
        verify(invoiceRepository).findById(invoiceId);
        verify(s3Service, never()).downloadInvoice(anyString());
    }

    private List<InvoiceData> prepareInvoiceData() {
        InvoiceSummarizedData summarized = new InvoiceSummarizedData();
        summarized.setType(InvoiceDataType.SUMMARIZED);
        summarized.setServiceName("whatsapp");
        summarized.setInvoiceNumber(testInvoice.getInvoiceNumber());
        summarized.setInvoiceInfo(prepareDataMessage());
        summarized.setNetAmount(BigDecimal.TEN);
        summarized.setGrossAmount(BigDecimal.TEN);
        summarized.setBusinessAccountId(testBusinessAccountId);

        InvoiceDetailedData detailed = new InvoiceDetailedData();
        detailed.setType(InvoiceDataType.DETAILED);
        detailed.setServiceName("whatsapp");
        detailed.setInvoiceNumber(testInvoice.getInvoiceNumber());
        detailed.setInvoiceInfo(prepareDataMessage());
        detailed.setBusinessAccountId(testBusinessAccountId);
        detailed.setBusinessPhoneNumbers(new HashMap<>());

        return List.of(summarized, detailed);
    }

    private InvoiceDataMessage prepareDataMessage() {
        return new InvoiceDataMessage(
                "Test company", "vatNumber",
                List.of("Some", "Address"), "CityCodeLine", true,
                customerUuid, 1, "Test Customer", "customer VAT",
                "customerInfo", 1, LocalDate.of(2020, 1, 1),
                BigDecimal.ONE, "EN", "address", "111111", "City",
                "region", "country", "delivery address", "postalCode", "cityDelivery",
                "regionDelivery", "countryDelivery", false, ISOCurrencyCodes.CHF,
                LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31), 10,
                null, null);
    }
}
