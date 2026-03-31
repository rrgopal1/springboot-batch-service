package com.rr.stockfeed;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/**
 * Smoke test that verifies the Spring application context loads without errors.
 *
 * <p>Uses an in-memory H2 datasource and disables batch job auto-run so the
 * test does not require a live MySQL instance.
 */
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.batch.job.enabled=false",
        "spring.sql.init.mode=always",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
class StockfeedApplicationTests {

    @Test
    void contextLoads() {
        // Verifies that all beans are created and wired correctly.
    }
}
