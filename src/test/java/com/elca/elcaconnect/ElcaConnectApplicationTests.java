package com.elca.elcaconnect;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(properties = {"app.medication.scheduler.enabled=false"})
@ActiveProfiles("local")
class ElcaConnectApplicationTests {

    @Test
    void contextLoads() {
    }

}
