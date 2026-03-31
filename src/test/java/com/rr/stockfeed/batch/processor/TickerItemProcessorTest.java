package com.rr.stockfeed.batch.processor;

import com.rr.stockfeed.entity.StockData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link TickerItemProcessor}.
 *
 * <p>No Spring context is loaded; the processor is tested in isolation.
 */
class TickerItemProcessorTest {

    private TickerItemProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new TickerItemProcessor();
    }

    @Test
    @DisplayName("Valid record with a ticker symbol passes through unchanged")
    void process_validRecord_returnsSameInstance() throws Exception {
        StockData input = new StockData();
        input.setStockTicker("AA");
        input.setTradingQtr((short) 1);

        StockData result = processor.process(input);

        assertThat(result).isSameAs(input);
    }

    @Test
    @DisplayName("Record with null ticker is filtered out (returns null)")
    void process_nullTicker_returnsNull() throws Exception {
        StockData input = new StockData();
        input.setStockTicker(null);

        StockData result = processor.process(input);

        assertThat(result).isNull();
    }

    @Test
    @DisplayName("Record with blank ticker is filtered out (returns null)")
    void process_blankTicker_returnsNull() throws Exception {
        StockData input = new StockData();
        input.setStockTicker("   ");

        StockData result = processor.process(input);

        assertThat(result).isNull();
    }

    @Test
    @DisplayName("Record with empty string ticker is filtered out (returns null)")
    void process_emptyTicker_returnsNull() throws Exception {
        StockData input = new StockData();
        input.setStockTicker("");

        StockData result = processor.process(input);

        assertThat(result).isNull();
    }

    @Test
    @DisplayName("Processor does not mutate field values of a valid record")
    void process_validRecord_doesNotMutateFields() throws Exception {
        StockData input = new StockData();
        input.setStockTicker("BA");
        input.setTradingQtr((short) 2);

        processor.process(input);

        assertThat(input.getStockTicker()).isEqualTo("BA");
        assertThat(input.getTradingQtr()).isEqualTo((short) 2);
    }
}
