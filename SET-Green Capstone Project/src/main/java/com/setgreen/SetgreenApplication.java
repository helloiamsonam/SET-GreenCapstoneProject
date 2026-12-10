package com.setgreen;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class SetgreenApplication {

    public static void main(String[] args) {
        SpringApplication.run(SetgreenApplication.class, args);
    }
}
