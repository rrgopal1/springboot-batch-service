package com.rr.stockfeed.batch.listener;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.listener.JobExecutionListenerSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Spring Batch {@link org.springframework.batch.core.JobExecutionListener} that
 * runs after the stock-data import job finishes.
 *
 * <p>On successful completion the listener logs a record count so operators can
 * quickly verify that rows were actually written. No business logic is performed
 * here; this is purely observability / operational feedback.
 */
@Slf4j
@Component
public class JobCompletionNotificationListener extends JobExecutionListenerSupport {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public JobCompletionNotificationListener(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Called by Spring Batch after the job finishes (whether successfully or not).
     *
     * <p>When the status is {@link BatchStatus#COMPLETED} a row count is fetched
     * from {@code dj_index_data} and written to the application log.
     *
     * @param jobExecution metadata about the completed job run
     */
    @Override
    public void afterJob(JobExecution jobExecution) {
        if (jobExecution.getStatus() == BatchStatus.COMPLETED) {
            log.info("Job '{}' completed successfully.", jobExecution.getJobInstance().getJobName());

            Long count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM dj_index_data", Long.class);
            log.info("Total stock records in database after job run: {}", count);
        } else {
            log.warn("Job '{}' finished with status: {}",
                    jobExecution.getJobInstance().getJobName(),
                    jobExecution.getStatus());
        }
    }
}
