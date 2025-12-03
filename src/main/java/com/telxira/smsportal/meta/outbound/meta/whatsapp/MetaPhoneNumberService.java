package com.telxira.smsportal.meta.outbound.meta.whatsapp;

import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.PhoneNumberStatus;
import com.telxira.smsportal.meta.core.model.WhatsAppPhoneNumber;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.expose.tenancy.MetaAccountInputData;
import com.telxira.smsportal.meta.expose.tenancy.MetaAccountUpdateInputData;
import com.telxira.smsportal.meta.expose.tenancy.MetaPhoneNumberDto;
import com.telxira.smsportal.meta.outbound.persistence.MetaPhoneNumberEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MetaPhoneNumberService {

    private final MetaPhoneNumberEntityRepository phoneNumberEntityRepository;
    private final MetaPhoneNumberMapper metaPhoneNumberMapper;
    private final MetaAccountRepository metaAccountRepository;

    public Mono<List<MetaPhoneNumberDto>> mergePhoneNumbersWithStatuses(List<WhatsAppPhoneNumber> phoneNumbers, String businessAccountId) {
        List<MetaPhoneNumber> existingPhoneNumbers = phoneNumberEntityRepository.findAllByAccount_businessAccountId(businessAccountId);

        List<MetaPhoneNumberDto> phoneNumberDtos = existingPhoneNumbers.stream()
                .map(phone -> {
                    PhoneNumberStatus status = phoneNumbers.stream()
                            .filter(whatsAppPhoneNumber -> whatsAppPhoneNumber.numberId().equals(phone.source()))
                            .findFirst()
                            .map(WhatsAppPhoneNumber::status)
                            .orElse(null);
                    return metaPhoneNumberMapper.mapToDto(phone, status);
                })
                .toList();

        return Mono.just(phoneNumberDtos);
    }

    public Mono<List<MetaPhoneNumberDto>> getPhoneNumbersFromDatabase(String businessAccountId) {
        return Mono.just(
                phoneNumberEntityRepository.findAllByAccount_businessAccountId(businessAccountId).stream()
                        .map(phone -> metaPhoneNumberMapper.mapToDto(phone, null))
                        .toList()
        );
    }

    public Mono<Void> handlePhoneNumbersOnCreate(MetaAccount account, MetaAccountInputData input) {
        List<MetaPhoneNumber> phoneNumbers = input.phoneNumbers().stream()
                .map(phoneInput -> new MetaPhoneNumber()
                        .account(account)
                        .source(phoneInput.phoneNumberId())
                        .externalId(UUID.randomUUID())
                        .phoneNumber(phoneInput.phoneNumber())
                        .name(phoneInput.name())
                        .isActive(phoneInput.isActive())
                        .status(phoneInput.metaStatus() == null ? null :PhoneNumberStatus.valueOf(phoneInput.metaStatus())))
                .toList();

        phoneNumberEntityRepository.saveAll(phoneNumbers);
        return Mono.empty();
    }

    public Mono<Void> handlePhoneNumbersOnUpdate(String businessAccountId, MetaAccountUpdateInputData input) {
        List<MetaPhoneNumber> existingPhoneNumbers = phoneNumberEntityRepository.findAllByAccount_businessAccountId(businessAccountId);
        Optional<MetaAccount> account = metaAccountRepository.findByBusinessAccountId(businessAccountId);

        Map<String, MetaPhoneNumber> existingPhoneNumbersMap = existingPhoneNumbers.stream()
                .collect(Collectors.toMap(MetaPhoneNumber::source, phone -> phone));

        List<MetaPhoneNumber> updatedPhoneNumbers = input.phoneNumbers().stream()
                .map(phoneInput -> {
                    MetaPhoneNumber metaPhoneNumber = existingPhoneNumbersMap.get(phoneInput.phoneNumberId());
                    if (metaPhoneNumber == null) {
                        return new MetaPhoneNumber()
                                .account(account.get())
                                .source(phoneInput.phoneNumberId())
                                .phoneNumber(phoneInput.phoneNumber())
                                .name(phoneInput.name())
                                .isActive(phoneInput.isActive())
                                .externalId(UUID.randomUUID())
                                .pin(phoneInput.pin());
                    }
                    metaPhoneNumber.isActive(phoneInput.isActive());
                    return metaPhoneNumber;
                })
                .toList();

        phoneNumberEntityRepository.saveAll(updatedPhoneNumbers);

        return Mono.empty();
    }

    public List<MetaPhoneNumberDto> getPhoneNumbersForAccount(MetaAccount account) {
        return phoneNumberEntityRepository.findAllByAccount(account).stream()
                .map(phone -> metaPhoneNumberMapper.mapToDto(phone, phone.status()))
                .toList();
    }

    public Mono<Boolean> findByPhoneNumberId(String phoneNumberId) {
        return Mono.fromCallable(() -> phoneNumberEntityRepository.findBySource(phoneNumberId))
                .map(Optional::isPresent);
    }
}