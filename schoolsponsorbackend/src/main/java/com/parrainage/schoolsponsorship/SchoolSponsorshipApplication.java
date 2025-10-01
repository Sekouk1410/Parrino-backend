package com.parrainage.schoolsponsorship;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Application principale pour le système de parrainage scolaire
 * 
 * @author Parrainage Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableAsync
@EnableTransactionManagement
public class SchoolSponsorshipApplication {

    public static void main(String[] args) {
        SpringApplication.run(SchoolSponsorshipApplication.class, args);
    }
}