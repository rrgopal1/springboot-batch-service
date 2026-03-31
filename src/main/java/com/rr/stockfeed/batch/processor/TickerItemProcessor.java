package com.rr.stockfeed.batch.processor;

import com.rr.stockfeed.entity.StockData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;

/**
 * Spring Batch {@link ItemProcessor} that validates each {@link StockData} record
 * before it is written to the database.
 *
 * <p>Records with a {@code null} or blank stock ticker are considered invalid and
 * are filtered out by returning {@code null} (Spring Batch skips {@code null}
 * results from processors). All valid records pass through unchanged; field-level
 * transformation is intentionally avoided here to keep concerns separated — the
 * {@code FileLineTokenizer} handles sanitisation at read time.
 */
@Slf4j
public class TickerItemProcessor implements ItemProcessor<StockData, StockData> {

    /**
     * Validates a {@link StockData} record read from the CSV input.
     *
     * @param stockData the item produced by the item reader; never {@code null}
     * @return the same {@code stockData} instance if valid, or {@code null} to skip it
     */
    @Override
    public StockData process(StockData stockData) {
        if (stockData.getStockTicker() == null || stockData.getStockTicker().isBlank()) {
            log.warn("Skipping record with null/blank stock ticker: {}", stockData);
            return null;
        }
        log.debug("Processing stock ticker: {}", stockData.getStockTicker());
        return stockData;
    }
}
