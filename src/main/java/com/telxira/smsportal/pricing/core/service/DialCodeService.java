package com.telxira.smsportal.pricing.core.service;

import com.telxira.smsportal.meta.core.model.DictionaryDialCode;
import com.telxira.smsportal.meta.core.require.DictionaryDialCodesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DialCodeService {

    public DictionaryDialCode findDialCodeFromPhoneNumber(String msisdn,
                                                          List<DictionaryDialCode> dictionaryDialCodes) {
        String phoneNumber = msisdn.replace("+", "");
        String firstDigit = phoneNumber.substring(0, 1);

        List<DictionaryDialCode> matchingDialCodes = dictionaryDialCodes.stream()
                .filter(d -> d.getDialCode().startsWith(firstDigit))
                .sorted((d1, d2) -> Integer.compare(d2.getDialCode().length(), d1.getDialCode().length()))
                .filter(dialCode -> phoneNumber.startsWith(dialCode.getDialCode()))
                .toList();

        if (!matchingDialCodes.isEmpty()) {
            return matchingDialCodes.stream()
                    .collect(Collectors.groupingBy(DictionaryDialCode::getDialCode))
                    .values().stream()
                    .filter(ddCodes -> ddCodes.size() > 1)
                    .map(ddCodes -> {
                        String countries = ddCodes.stream()
                                .map(DictionaryDialCode::getName)
                                .collect(Collectors.joining("/"));
                        String codes = ddCodes.stream()
                                .map(DictionaryDialCode::getCode)
                                .collect(Collectors.joining("/"));
                        return new DictionaryDialCode(firstDigit, countries, codes);
                    })
                    .findFirst()
                    .orElse(matchingDialCodes.get(0));
        }
        return new DictionaryDialCode(firstDigit, "Unknown", "");
    }

    public Optional<DictionaryDialCode> findDictionaryDialCode(List<DictionaryDialCode> allByDialCode) {
        return allByDialCode
                .stream()
                .map(DictionaryDialCode::getName)
                .distinct()
                .collect(Collectors.collectingAndThen(
                        Collectors.joining("/"),
                        name -> allByDialCode.stream().findFirst()
                                .map(record -> new DictionaryDialCode(record.getDialCode(), name, record.getCode()))
                ));
    }

}
