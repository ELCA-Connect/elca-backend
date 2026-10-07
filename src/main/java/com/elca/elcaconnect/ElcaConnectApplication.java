package com.elca.elcaconnect;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ElcaConnectApplication {

    public static void main(String[] args) {
        SpringApplication.run(ElcaConnectApplication.class, args);
    }

}
