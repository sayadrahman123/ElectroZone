package com.electrozone.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class ElectroZoneApplication {

    public static void main(String[] args) {
        SpringApplication.run(ElectroZoneApplication.class, args);
    }
}
