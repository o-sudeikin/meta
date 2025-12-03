package com.telxira.smsportal.meta.outbound.persistence;

import com.telxira.smsportal.meta.core.model.AuthInterCountry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AuthInterCountryEntityRepository extends JpaRepository<AuthInterCountry, Integer> {

    Optional<AuthInterCountry> findByCallingCode(int callingCode);

}
