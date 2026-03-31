package com.rr.stockfeed.controller;

import com.rr.stockfeed.dto.JobLaunchRequest;
import com.rr.stockfeed.entity.StockData;
import com.rr.stockfeed.repository.StockDataRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing stock-data query and batch-job trigger endpoints.
 *
 * <p>Base path: {@code /api/stock-data}
 *
 * <h3>Endpoints</h3>
 * <table border="1">
 *   <tr><th>Method</th><th>Path</th><th>Description</th></tr>
 *   <tr><td>POST</td><td>/bulk-insert</td><td>Launch a named Spring Batch job</td></tr>
 *   <tr><td>GET</td><td>/</td><td>Retrieve all stock records</td></tr>
 *   <tr><td>GET</td><td>/{ticker}</td><td>Find records by ticker symbol</td></tr>
 *   <tr><td>POST</td><td>/missing</td><td>Manually insert a single record</td></tr>
 * </table>
 */
@Slf4j
@RestController
@RequestMapping("api/stock-data")
public class StockDataController {

    private final StockDataRepository stockDataRepository;
    private final JobLauncher jobLauncher;
    private final ApplicationContext applicationContext;
    private final JobExplorer jobExplorer;

    @Autowired
    public StockDataController(StockDataRepository stockDataRepository,
                               JobLauncher jobLauncher,
                               ApplicationContext applicationContext,
                               JobExplorer jobExplorer) {
        this.stockDataRepository = stockDataRepository;
        this.jobLauncher = jobLauncher;
        this.applicationContext = applicationContext;
        this.jobExplorer = jobExplorer;
    }

    /**
     * Triggers a Spring Batch job by name with the supplied parameters.
     *
     * <p>The {@code name} field of the request body must match a {@link Job} bean
     * registered in the application context (e.g. {@code "stockdatajob"}).
     * The {@code jobParameters} map must include at minimum {@code file} pointing
     * to the classpath-relative CSV resource.
     *
     * @param request JSON body containing job name and parameters
     * @return the {@link ExitStatus} of the launched job execution
     * @throws Exception if the job cannot be found or fails to launch
     */
    @PostMapping("/bulk-insert")
    public ExitStatus runJob(@RequestBody JobLaunchRequest request) throws Exception {
        Job job = applicationContext.getBean(request.getName(), Job.class);
        JobParameters jobParameters = new JobParametersBuilder(
                request.toJobParameters(), jobExplorer)
                .getNextJobParameters(job)
                .toJobParameters();
        log.info("Launching job '{}' with parameters: {}", request.getName(), jobParameters);
        return jobLauncher.run(job, jobParameters).getExitStatus();
    }

    /**
     * Returns all stock records stored in the database.
     *
     * @return iterable of every {@link StockData} row
     */
    @GetMapping
    public Iterable<StockData> getAllStockData() {
        return stockDataRepository.findAll();
    }

    /**
     * Returns all records for the given stock ticker symbol.
     *
     * @param ticker the ticker symbol to look up (e.g. {@code "AA"})
     * @return list of matching records, or an empty list when not found
     */
    @GetMapping("/{ticker}")
    public List<StockData> getByTicker(@PathVariable String ticker) {
        return stockDataRepository.findByStockTicker(ticker);
    }

    /**
     * Persists a single {@link StockData} record provided in the request body.
     *
     * <p>Intended for manual correction of missing or incomplete data rows
     * that were not captured by the batch import.
     *
     * @param stockData the record to save
     * @return the saved entity (with the generated {@code id} populated)
     */
    @PostMapping("/missing")
    public ResponseEntity<StockData> addMissingRecord(@RequestBody StockData stockData) {
        StockData saved = stockDataRepository.save(stockData);
        log.info("Manually inserted stock record: {}", saved);
        return ResponseEntity.ok(saved);
    }
}
