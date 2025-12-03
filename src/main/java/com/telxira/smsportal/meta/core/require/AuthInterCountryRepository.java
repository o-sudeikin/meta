
package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.model.AuthInterCountry;

import java.util.List;
import java.util.Optional;

public interface AuthInterCountryRepository {

    List<AuthInterCountry> findAll();

    Optional<AuthInterCountry> findByCallingCode(int callingCode);

    AuthInterCountry save(AuthInterCountry authInterCountry);

}
