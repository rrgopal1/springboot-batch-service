package com.rr.stockfeed;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Stock Feed Batch Service.
 *
 * <p>This Spring Boot application reads Dow Jones index data from a CSV file
 * and bulk-loads it into a MySQL database using Spring Batch. The import job
 * can be triggered via the REST API at {@code POST /api/stock-data/bulk-insert}.
 *
 * <p>See {@code README.md} for setup, configuration, and usage instructions.
 */
@SpringBootApplication
public class StockfeedApplication {

    public static void main(String[] args) {
        SpringApplication.run(StockfeedApplication.class, args);
    }
}
