package com.rr.stockfeed.config;

import com.rr.stockfeed.batch.listener.JobCompletionNotificationListener;
import com.rr.stockfeed.batch.processor.TickerItemProcessor;
import com.rr.stockfeed.batch.reader.FileLineTokenizer;
import com.rr.stockfeed.batch.reader.StockDataFieldSetMapper;
import com.rr.stockfeed.entity.StockData;
import io.micrometer.core.instrument.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.item.database.BeanPropertyItemSqlParameterSourceProvider;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.ConversionService;
import org.springframework.core.convert.converter.Converter;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.core.io.ClassPathResource;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Spring Batch job and infrastructure configuration for the stock-data import pipeline.
 *
 * <p>Defines all Spring Batch beans: the {@link FlatFileItemReader}, the
 * {@link TickerItemProcessor}, the {@link JdbcBatchItemWriter}, the single-step
 * {@link Job}, and a shared {@link ConversionService} used during CSV mapping.
 *
 * <h3>Pipeline overview</h3>
 * <pre>
 *  CSV file
 *    → FlatFileItemReader  (FileLineTokenizer + StockDataFieldSetMapper)
 *    → TickerItemProcessor (validates; filters blank tickers)
 *    → JdbcBatchItemWriter (bulk INSERT into dj_index_data)
 *    → JobCompletionNotificationListener (logs row count)
 * </pre>
 *
 * <p>The input file is resolved at runtime from the {@code file} job parameter,
 * allowing the same job definition to process different CSV files without
 * redeployment.
 */
@Slf4j
@Configuration
@EnableBatchProcessing
public class BatchConfiguration {

    @Autowired
    public JobBuilderFactory jobBuilderFactory;

    @Autowired
    public StepBuilderFactory stepBuilderFactory;

    // -------------------------------------------------------------------------
    // Reader
    // -------------------------------------------------------------------------

    /**
     * Step-scoped {@link FlatFileItemReader} that reads {@link StockData} records
     * from the CSV file specified by the {@code file} job parameter.
     *
     * <p>The reader skips the header line (line 1) and delegates tokenisation
     * and field mapping to {@link FileLineTokenizer} and {@link StockDataFieldSetMapper}.
     *
     * @param resource classpath-relative filename injected from the {@code file} job parameter
     * @return configured reader bean
     */
    @Bean
    @StepScope
    public FlatFileItemReader<StockData> reader(
            @Value("#{jobParameters[file]}") String resource) {

        FlatFileItemReader<StockData> reader = new FlatFileItemReader<>();
        reader.setResource(new ClassPathResource(resource));
        reader.setLinesToSkip(1); // skip CSV header row

        DefaultLineMapper<StockData> lineMapper = new DefaultLineMapper<>();
        lineMapper.setLineTokenizer(new FileLineTokenizer());
        lineMapper.setFieldSetMapper(new StockDataFieldSetMapper());
        reader.setLineMapper(lineMapper);

        return reader;
    }

    // -------------------------------------------------------------------------
    // Processor
    // -------------------------------------------------------------------------

    /**
     * Item processor that validates each {@link StockData} record.
     *
     * @return a new {@link TickerItemProcessor}
     */
    @Bean
    public TickerItemProcessor processor() {
        return new TickerItemProcessor();
    }

    // -------------------------------------------------------------------------
    // Writer
    // -------------------------------------------------------------------------

    /**
     * {@link JdbcBatchItemWriter} that bulk-inserts validated records into the
     * {@code dj_index_data} table using named parameters derived from
     * {@link StockData} bean properties.
     *
     * <p>The {@code id} column is intentionally omitted from the INSERT so that
     * the database auto-generates primary keys.
     *
     * @param dataSource the application data source
     * @return configured writer bean
     */
    @Bean
    public JdbcBatchItemWriter<StockData> writer(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<StockData>()
                .itemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>())
                .sql("INSERT INTO dj_index_data ("
                        + "  trading_qtr, stock_ticker, trading_date,"
                        + "  day_opening, day_high, day_low, day_closing, day_volume,"
                        + "  percent_change_price, percent_change_volume_over_last_week,"
                        + "  previous_week_volume, next_week_opening, next_week_closing,"
                        + "  percent_change_next_week_price, days_to_next_dividend,"
                        + "  percent_return_next_dividend"
                        + ") VALUES ("
                        + "  :tradingQtr, :stockTicker, :tradingDate,"
                        + "  :dayOpening, :dayHigh, :dayLow, :dayClosing, :dayVolume,"
                        + "  :percentChangePrice, :percentChangeVolumeOverLastWeek,"
                        + "  :previousWeekVolume, :nextWeekOpening, :nextWeekClosing,"
                        + "  :percentChangeNextWeekPrice, :daysToNextDividend,"
                        + "  :percentReturnNextDividend"
                        + ")")
                .beanMapped()
                .dataSource(dataSource)
                .build();
    }

    // -------------------------------------------------------------------------
    // Job & Step
    // -------------------------------------------------------------------------

    /**
     * Defines the {@code stockdatajob} Spring Batch job.
     *
     * <p>Uses a {@link RunIdIncrementer} so each API-triggered run gets a unique
     * run ID, allowing the same job to be re-executed on the same parameters.
     *
     * @param listener job completion listener for post-run verification logging
     * @param step1    the single processing step
     * @return the configured {@link Job}
     */
    @Bean
    public Job job(JobCompletionNotificationListener listener, Step step1) {
        return jobBuilderFactory.get("stockdatajob")
                .incrementer(new RunIdIncrementer())
                .listener(listener)
                .flow(step1)
                .end()
                .build();
    }

    /**
     * Single-step definition: read → process → write with a chunk size of 10.
     *
     * @param itemReader the step-scoped file reader
     * @param writer     the JDBC batch writer
     * @return the configured {@link Step}
     */
    @Bean
    public Step step1(FlatFileItemReader<StockData> itemReader,
                      JdbcBatchItemWriter<StockData> writer) {
        return stepBuilderFactory.get("step1")
                .<StockData, StockData>chunk(10)
                .reader(itemReader)
                .processor(processor())
                .writer(writer)
                .build();
    }

    // -------------------------------------------------------------------------
    // Conversion service
    // -------------------------------------------------------------------------

    /**
     * {@link ConversionService} with converters for types used in CSV field mapping.
     *
     * <ul>
     *   <li>{@code String → LocalDate}: parses {@code MM/dd/yyyy} formatted date strings.</li>
     *   <li>{@code String → BigDecimal}: strips non-numeric characters before parsing.</li>
     * </ul>
     *
     * @return configured conversion service
     */
    @Bean
    public ConversionService dtoConversionService() {
        DefaultConversionService service = new DefaultConversionService();
        DefaultConversionService.addDefaultConverters(service);

        service.addConverter(new Converter<String, LocalDate>() {
            private final DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern("MM/dd/yyyy");

            @Override
            public LocalDate convert(String text) {
                try {
                    return LocalDate.parse(text, formatter);
                } catch (Exception e) {
                    throw new RuntimeException("Cannot parse date: " + text, e);
                }
            }
        });

        service.addConverter(new Converter<String, BigDecimal>() {
            @Override
            public BigDecimal convert(String text) {
                try {
                    String cleaned = text.replaceAll("[^\\d.]", "");
                    return StringUtils.isNotEmpty(cleaned)
                            ? new BigDecimal(cleaned)
                            : BigDecimal.ZERO;
                } catch (Exception e) {
                    throw new RuntimeException("Cannot parse decimal: " + text, e);
                }
            }
        });

        return service;
    }
}
