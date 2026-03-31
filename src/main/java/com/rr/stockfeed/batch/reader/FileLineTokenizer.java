package com.rr.stockfeed.batch.reader;

import io.micrometer.core.instrument.util.StringUtils;
import org.springframework.batch.item.file.transform.DefaultFieldSetFactory;
import org.springframework.batch.item.file.transform.FieldSet;
import org.springframework.batch.item.file.transform.FieldSetFactory;
import org.springframework.batch.item.file.transform.LineTokenizer;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom {@link LineTokenizer} for the Dow Jones Index CSV format.
 *
 * <p>Splits each CSV line on commas and applies field-specific sanitisation:
 * <ul>
 *   <li>Numeric price/percentage fields (open, high, low, close, change metrics)
 *       have non-numeric characters stripped and default to {@code "0.00"} when blank.</li>
 *   <li>Integer fields (quarter, volume, previous-week volume, days to dividend,
 *       percent-return) default to {@code "0"} when blank.</li>
 * </ul>
 *
 * <p>Field order matches the CSV header row exactly:
 * <pre>
 * quarter, stock, date, open, high, low, close, volume,
 * percent_change_price, percent_change_volume_over_last_wk,
 * previous_weeks_volume, next_weeks_open, next_weeks_close,
 * percent_change_next_weeks_price, days_to_next_dividend,
 * percent_return_next_dividend
 * </pre>
 */
public class FileLineTokenizer implements LineTokenizer {

    private static final String DELIMITER = ",";

    /** Canonical field names that align with {@link StockDataFieldSetMapper} key lookups. */
    private static final String[] NAMES = {
            "quarter", "stock", "date",
            "open", "high", "low", "close", "volume",
            "percent_change_price", "percent_change_volume_over_last_wk",
            "previous_weeks_volume", "next_weeks_open", "next_weeks_close",
            "percent_change_next_weeks_price", "days_to_next_dividend",
            "percent_return_next_dividend"
    };

    /** Column indices whose values are decimal prices or percentage metrics. */
    private static final int[] DECIMAL_INDICES = {3, 4, 5, 6, 8, 9, 11, 12};

    /** Column indices whose values are integers; blank entries default to "0". */
    private static final int[] INTEGER_INDICES = {0, 7, 10, 13, 14, 15};

    private final FieldSetFactory fieldSetFactory = new DefaultFieldSetFactory();

    /**
     * Tokenizes a single CSV record into a named {@link FieldSet}.
     *
     * @param record one line from the CSV file; must not be {@code null}
     * @return a {@link FieldSet} keyed by {@link #NAMES}
     * @throws RuntimeException if a decimal field cannot be parsed
     */
    @Override
    public FieldSet tokenize(String record) {
        String[] fields = record.split(DELIMITER);
        List<String> parsedFields = new ArrayList<>(fields.length);

        for (int i = 0; i < fields.length; i++) {
            parsedFields.add(fields[i]);
        }

        // Sanitise integer fields: replace blank with "0"
        for (int idx : INTEGER_INDICES) {
            if (idx < parsedFields.size() && parsedFields.get(idx).isEmpty()) {
                parsedFields.set(idx, "0");
            }
        }

        // Sanitise decimal fields: strip non-numeric chars, default blank to "0.00"
        for (int idx : DECIMAL_INDICES) {
            if (idx < parsedFields.size()) {
                try {
                    String text = parsedFields.get(idx).replaceAll("[^\\d.]", "");
                    parsedFields.set(idx, StringUtils.isNotEmpty(text) ? text : "0.00");
                } catch (Exception e) {
                    throw new RuntimeException("Failed to sanitise field at index " + idx, e);
                }
            }
        }

        return fieldSetFactory.create(parsedFields.toArray(new String[0]), NAMES);
    }
}
