package com.accenture.carddemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CardDemo Cloud — AWS Cloud-Native modernization of AWS CardDemo.
 *
 * <p>Origin: AWS CardDemo (COBOL / CICS / VSAM credit-card application).
 * This module re-implements the online (CICS BMS) and batch (JCL) functions
 * as a single Spring Boot service backed by Aurora PostgreSQL.</p>
 */
@SpringBootApplication
public class CardDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(CardDemoApplication.class, args);
    }
}
