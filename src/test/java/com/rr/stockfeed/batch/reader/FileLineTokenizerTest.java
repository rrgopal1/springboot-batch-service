package com.rr.stockfeed.batch.reader;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.batch.item.file.transform.FieldSet;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link FileLineTokenizer}.
 *
 * <p>Verifies that CSV lines are correctly split and sanitised without requiring
 * any Spring context.
 */
class FileLineTokenizerTest {

    private FileLineTokenizer tokenizer;

    @BeforeEach
    void setUp() {
        tokenizer = new FileLineTokenizer();
    }

    @Test
    @DisplayName("Typical CSV line is tokenized with correct field count and values")
    void tokenize_typicalLine_parsesAllFields() {
        // Sample line from dow_jones_index.csv (header stripped by reader)
        String line = "1,AA,1/7/2011,$15.82,$16.72,$15.78,$16.42,239655616,"
                + "3.79267,0,,,$16.71,$17.97,7.67,26,0.182704";

        FieldSet fieldSet = tokenizer.tokenize(line);

        assertThat(fieldSet.readString("stock")).isEqualTo("AA");
        assertThat(fieldSet.readString("quarter")).isEqualTo("1");
        // Dollar sign stripped from price fields
        assertThat(fieldSet.readString("open")).isEqualTo("15.82");
        assertThat(fieldSet.readString("high")).isEqualTo("16.72");
    }

    @Test
    @DisplayName("Empty decimal field defaults to '0.00'")
    void tokenize_emptyDecimalField_defaultsToZeroPointZero() {
        // open (index 3) is empty
        String line = "1,AA,1/7/2011,,,$15.78,$16.42,239655616,"
                + "3.79267,0,,,$16.71,$17.97,7.67,26,0.182704";

        FieldSet fieldSet = tokenizer.tokenize(line);

        assertThat(fieldSet.readString("open")).isEqualTo("0.00");
    }

    @Test
    @DisplayName("Empty integer field (volume) defaults to '0'")
    void tokenize_emptyVolumeField_defaultsToZero() {
        // volume (index 7) is empty
        String line = "1,AA,1/7/2011,$15.82,$16.72,$15.78,$16.42,,"
                + "3.79267,0,,,$16.71,$17.97,7.67,26,0.182704";

        FieldSet fieldSet = tokenizer.tokenize(line);

        assertThat(fieldSet.readString("volume")).isEqualTo("0");
    }

    @Test
    @DisplayName("Dollar sign is stripped from price fields")
    void tokenize_priceWithDollarSign_stripsNonNumericChars() {
        String line = "1,AA,1/7/2011,$15.82,$16.72,$15.78,$16.42,100000,"
                + "3.79267,0,,,$16.71,$17.97,7.67,26,0.182704";

        FieldSet fieldSet = tokenizer.tokenize(line);

        assertThat(fieldSet.readString("open")).isEqualTo("15.82");
        assertThat(fieldSet.readString("close")).isEqualTo("16.42");
    }

    @Test
    @DisplayName("Returned FieldSet uses the canonical field names")
    void tokenize_returnsFieldSetWithExpectedNames() {
        String line = "1,AA,1/7/2011,$15.82,$16.72,$15.78,$16.42,100000,"
                + "3.79267,0,,,$16.71,$17.97,7.67,26,0.182704";

        FieldSet fieldSet = tokenizer.tokenize(line);

        // Verify that named access works for all key fields
        assertThat(fieldSet.readString("quarter")).isNotNull();
        assertThat(fieldSet.readString("stock")).isNotNull();
        assertThat(fieldSet.readString("date")).isNotNull();
        assertThat(fieldSet.readString("percent_change_price")).isNotNull();
        assertThat(fieldSet.readString("percent_return_next_dividend")).isNotNull();
    }
}
