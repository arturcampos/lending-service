package com.workshop.lending;

import java.time.Clock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class LendingApplication {
    public static void main(String[] args) {
        SpringApplication.run(LendingApplication.class, args);
    }

    /** G2: all code reads time from this clock. Tests swap it for a movable one. */
    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }
}