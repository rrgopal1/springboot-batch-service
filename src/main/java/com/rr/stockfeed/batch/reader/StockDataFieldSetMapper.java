package com.rr.stockfeed.batch.reader;

import com.rr.stockfeed.entity.StockData;
import org.springframework.batch.item.file.mapping.FieldSetMapper;
import org.springframework.batch.item.file.transform.FieldSet;

/**
 * Maps a tokenised CSV {@link FieldSet} to a {@link StockData} entity.
 *
 * <p>Works in tandem with {@link FileLineTokenizer}: the field names used
 * in {@code fieldSet.readXxx("fieldName")} calls must exactly match the
 * names declared in {@code FileLineTokenizer.NAMES}.
 *
 * <p>Date values are parsed with the pattern {@code MM/dd/yyyy} (capital MM
 * = month; lowercase mm = minutes).
 */
public class StockDataFieldSetMapper implements FieldSetMapper<StockData> {

    private static final String DATE_PATTERN = "MM/dd/yyyy";

    /**
     * Converts the supplied {@link FieldSet} into a populated {@link StockData} instance.
     *
     * @param fieldSet named fields produced by {@link FileLineTokenizer}
     * @return a new {@link StockData} with all fields populated
     */
    @Override
    public StockData mapFieldSet(FieldSet fieldSet) {
        StockData stockData = new StockData();
        stockData.setTradingQtr(fieldSet.readShort("quarter"));
        stockData.setStockTicker(fieldSet.readString("stock"));
        stockData.setTradingDate(fieldSet.readDate("date", DATE_PATTERN));
        stockData.setDayOpening(fieldSet.readBigDecimal("open"));
        stockData.setDayHigh(fieldSet.readBigDecimal("high"));
        stockData.setDayLow(fieldSet.readBigDecimal("low"));
        stockData.setDayClosing(fieldSet.readBigDecimal("close"));
        stockData.setDayVolume(fieldSet.readLong("volume"));
        stockData.setPercentChangePrice(fieldSet.readDouble("percent_change_price"));
        stockData.setPercentChangeVolumeOverLastWeek(fieldSet.readDouble("percent_change_volume_over_last_wk"));
        stockData.setPreviousWeekVolume(fieldSet.readLong("previous_weeks_volume"));
        stockData.setNextWeekOpening(fieldSet.readBigDecimal("next_weeks_open"));
        stockData.setNextWeekClosing(fieldSet.readBigDecimal("next_weeks_close"));
        stockData.setPercentChangeNextWeekPrice(fieldSet.readBigDecimal("percent_change_next_weeks_price"));
        stockData.setDaysToNextDividend(fieldSet.readInt("days_to_next_dividend"));
        stockData.setPercentReturnNextDividend(fieldSet.readDouble("percent_return_next_dividend"));
        return stockData;
    }
}
