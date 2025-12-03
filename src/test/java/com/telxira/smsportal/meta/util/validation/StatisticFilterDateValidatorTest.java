package com.telxira.smsportal.meta.util.validation;

import com.telxira.smsportal.meta.expose.StatisticsCountFilters;
import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.stream.Stream;

public class StatisticFilterDateValidatorTest {
    private StatisticFilterDateValidator validator;
    private ConstraintValidatorContext context;
    private ValidDateStatisticFilter validDateAnnotation;

    @BeforeEach
    void setUp() {
        validator = new StatisticFilterDateValidator();
        context = Mockito.mock(ConstraintValidatorContext.class);
        validDateAnnotation = Mockito.mock(ValidDateStatisticFilter.class);
    }

    @ParameterizedTest
    @MethodSource("provideTestArgs")
    void isValidTest(boolean successful, StatisticsCountFilters filters) {
        //when
        Mockito.when(validDateAnnotation.maxRangeDays()).thenReturn(90);

        //then
        validator.initialize(validDateAnnotation);
        boolean validationResult = validator.isValid(filters, context);
        Assertions.assertEquals(successful, validationResult);
    }

    static Stream<Arguments> provideTestArgs() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return Stream.of(
                //1 m range
                Arguments.of(true, StatisticsCountFilters.builder()
                        .from(LocalDate.parse("2024-01-01", formatter))
                        .to(LocalDate.parse("2024-02-01", formatter))
                        .build()),
//                //90 days range
                Arguments.of(true, StatisticsCountFilters.builder()
                        .from(LocalDate.parse("2024-01-01"))
                        .to(LocalDate.parse("2024-03-31"))
                        .build()
                ),
//                //91 days range
                Arguments.of(false, StatisticsCountFilters.builder()
                        .from(LocalDate.parse("2024-01-01"))
                        .to(LocalDate.parse("2024-04-01"))
                        .build()),
//                //over 91 day
                Arguments.of(false, StatisticsCountFilters.builder()
                        .from(LocalDate.parse("2024-01-01"))
                        .to(LocalDate.parse("2024-10-01"))
                        .build())

        );
    }
}
