package com.rr.stockfeed.dto;

import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;

import java.util.Properties;

/**
 * Data transfer object used to trigger a Spring Batch job via the REST API.
 *
 * <p>Clients POST this object to {@code /api/stock-data/bulk-insert}.
 * The {@code name} field must match a {@link org.springframework.batch.core.Job}
 * bean name registered in the application context, and {@code jobParameters}
 * should contain at minimum a {@code file} key with the classpath-relative
 * CSV filename to process.
 *
 * <p>Example JSON payload:
 * <pre>{@code
 * {
 *   "name": "stockdatajob",
 *   "jobParameters": { "file": "dow_jones_index.csv" }
 * }
 * }</pre>
 */
public class JobLaunchRequest {

    /** Name of the Spring Batch job bean to launch. */
    private String name;

    /** Raw job parameters as key-value string pairs. */
    private Properties jobParameters;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Properties getJobParameters() {
        return jobParameters;
    }

    public void setJobParameters(Properties jobParameters) {
        this.jobParameters = jobParameters;
    }

    /**
     * Converts the raw properties into a typed {@link JobParameters} object
     * suitable for passing directly to {@link org.springframework.batch.core.launch.JobLauncher}.
     *
     * @return Spring Batch {@link JobParameters} built from {@link #jobParameters}
     */
    public JobParameters toJobParameters() {
        Properties properties = new Properties();
        properties.putAll(this.jobParameters);
        return new JobParametersBuilder(properties).toJobParameters();
    }
}
