package com.elca.elcaconnect;

import net.javacrumbs.shedlock.spring.annotation.EnableSchedulerLock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@ConfigurationPropertiesScan
@EnableSchedulerLock(defaultLockAtMostFor = "PT10M")
public class ElcaConnectApplication {

    public static void main(String[] args) {
        SpringApplication.run(ElcaConnectApplication.class, args);
    }

}
