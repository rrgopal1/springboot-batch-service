package com.rr.stockfeed.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

/**
 * JPA entity representing a single Dow Jones index trading record.
 *
 * <p>Maps to the {@code dj_index_data} database table. Each record captures
 * price, volume, and derived metrics for one stock on one trading date.
 * Hibernate's default {@code SpringPhysicalNamingStrategy} converts camelCase
 * field names to the corresponding snake_case column names automatically.
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "dj_index_data")
@NamedQuery(
        name = "StockData.findByStockTicker",
        query = "SELECT s FROM StockData s WHERE s.stockTicker = ?1"
)
public class StockData {

    /** Auto-generated surrogate primary key. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Fiscal quarter in which the trade occurred (1–4). */
    private Short tradingQtr;

    /** Stock ticker symbol (e.g. "AA", "BA"). */
    private String stockTicker;

    /** Date of the trading session. */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "MM/dd/yyyy")
    private Date tradingDate;

    /** Opening price for the day. */
    private BigDecimal dayOpening;

    /** Intraday high price. */
    private BigDecimal dayHigh;

    /** Intraday low price. */
    private BigDecimal dayLow;

    /** Closing price for the day. */
    private BigDecimal dayClosing;

    /** Total share volume traded during the session. */
    private Long dayVolume;

    /** Percentage change in closing price vs. prior week's close. */
    private Double percentChangePrice;

    /** Percentage change in trading volume vs. prior week. */
    private Double percentChangeVolumeOverLastWeek;

    /** Share volume from the prior week. */
    private Long previousWeekVolume;

    /** Next week's opening price. */
    private BigDecimal nextWeekOpening;

    /** Next week's closing price. */
    private BigDecimal nextWeekClosing;

    /** Percentage change in price over the next week. */
    private BigDecimal percentChangeNextWeekPrice;

    /** Number of days until the next dividend payment. */
    private Integer daysToNextDividend;

    /** Percentage return from the next dividend. */
    private Double percentReturnNextDividend;
}
