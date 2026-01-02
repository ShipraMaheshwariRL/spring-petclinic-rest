package org.springframework.samples.petclinic;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = PetClinicApplication.class)
class SpringConfigTests {

    @Test
    void contextLoads() {
        // Test the Spring configuration
        assertTrue(true); // Verify Spring context loads successfully
    }
}
