package com.telxira.smsportal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import reactivefeign.spring.config.EnableReactiveFeignClients;

@EnableAsync
@EnableReactiveFeignClients
@SpringBootApplication
class MetaApplication {

    public static void main(String[] args) {
        SpringApplication.run(MetaApplication.class, args);
    }
}
