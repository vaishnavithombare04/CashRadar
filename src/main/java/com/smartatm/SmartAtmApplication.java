package com.smartatm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * Main entry point for the Smart ATM Cash Availability & Locator System.
 */
@SpringBootApplication
public class SmartAtmApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(SmartAtmApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(SmartAtmApplication.class, args);
    }
}

