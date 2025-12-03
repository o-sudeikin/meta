package com.telxira.smsportal.pricing.core.service;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.core.model.DictionaryDialCode;
import com.telxira.smsportal.meta.core.require.DictionaryDialCodesRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(MockedRabbitMqConfig.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class DialCodeServiceTest {

    private final List<DictionaryDialCode> dictionaryDialCodes = new ArrayList<>();

    @Autowired
    private DialCodeService dialCodeService;

    @Autowired
    private DictionaryDialCodesRepository dictionaryDialCodesRepository;

    @BeforeAll
    void setUp() {
        dictionaryDialCodes.addAll(dictionaryDialCodesRepository.findAll());
    }

    @Test
    void shouldTwoDigitsCodeFindDialCodeFromPhoneNumberTest() {
        String msisdn = "+48760000000";
        DictionaryDialCode dictionaryDialCode =
                dialCodeService.findDialCodeFromPhoneNumber(msisdn, dictionaryDialCodes);
        assertEquals(new DictionaryDialCode("48", "Poland", "PL"), dictionaryDialCode);
    }

    @Test
    void shouldThreeDigitsCodeFindDialCodeFromPhoneNumberTest() {
        String msisdn = "+380760000000";
        DictionaryDialCode dictionaryDialCode =
                dialCodeService.findDialCodeFromPhoneNumber(msisdn, dictionaryDialCodes);
        assertEquals(new DictionaryDialCode("380", "Ukraine", "UA"), dictionaryDialCode);
    }

    @Test
    void shouldFindNotFindDialCodeFromPhoneNumberTest() {
        String msisdn = "+22760000000";
        DictionaryDialCode dictionaryDialCode =
                dialCodeService.findDialCodeFromPhoneNumber(msisdn, dictionaryDialCodes);
        assertEquals(new DictionaryDialCode("2", "Unknown", ""), dictionaryDialCode);
    }

    @Test
    void shouldDuplicateCodeFindNotFindDialCodeFromPhoneNumberTest() {
        String msisdn = "+1760000000";
        DictionaryDialCode dictionaryDialCode =
                dialCodeService.findDialCodeFromPhoneNumber(msisdn, dictionaryDialCodes);
        assertEquals(new DictionaryDialCode("1", "Canada/USA", "CA/US"), dictionaryDialCode);
    }

    @Test
    void shouldFindDictionaryDialCodeTest() {
        List<DictionaryDialCode> allByDialCode = dictionaryDialCodesRepository.findAllByDialCode("48");
        Optional<DictionaryDialCode> dictionaryDialCode =
                dialCodeService.findDictionaryDialCode(allByDialCode);
        assertEquals(new DictionaryDialCode("48", "Poland", "PL"), dictionaryDialCode.get());
    }

    @Test
    void shouldDuplicateFindDictionaryDialCodeTest() {
        List<DictionaryDialCode> allByDialCode = dictionaryDialCodesRepository.findAllByDialCode("1");
        Optional<DictionaryDialCode> dictionaryDialCode =
                dialCodeService.findDictionaryDialCode(allByDialCode);
        assertEquals(new DictionaryDialCode("1", "Canada/USA", "CA"), dictionaryDialCode.get());
    }

}
