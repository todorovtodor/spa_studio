package com.spawellness;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SpaServicesApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpaServicesApplication.class, args);
    }

}
