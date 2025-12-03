package com.telxira.smsportal.common.security.annotations;

import com.telxira.smsportal.common.security.SecurityValidator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface CheckAccountAccess {
    Class<? extends SecurityValidator> validator();
}