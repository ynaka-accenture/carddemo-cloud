package com.accenture.carddemo.controller;

import com.accenture.carddemo.batch.BatchConfig;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Triggers batch jobs on demand (replacing JCL submission). Admin-only.
 */
@Tag(name = "Batch", description = "Batch job launcher (JCL equivalent) - admin only")
@RestController
@RequestMapping("/api/batch")
public class BatchJobController {

    private final JobLauncher jobLauncher;
    private final Job interestCalculationJob;
    private final Job transactionPostingJob;

    public BatchJobController(JobLauncher jobLauncher,
                              @Qualifier(BatchConfig.INTEREST_JOB) Job interestCalculationJob,
                              @Qualifier(BatchConfig.POSTING_JOB) Job transactionPostingJob) {
        this.jobLauncher = jobLauncher;
        this.interestCalculationJob = interestCalculationJob;
        this.transactionPostingJob = transactionPostingJob;
    }

    @PostMapping("/interest-calculation")
    public Map<String, Object> runInterest() throws Exception {
        return launch(interestCalculationJob);
    }

    @PostMapping("/transaction-posting")
    public Map<String, Object> runPosting() throws Exception {
        return launch(transactionPostingJob);
    }

    private Map<String, Object> launch(Job job) throws Exception {
        JobParameters params = new JobParametersBuilder()
                .addLong("ts", System.currentTimeMillis())
                .toJobParameters();
        var exec = jobLauncher.run(job, params);
        return Map.of(
                "job", job.getName(),
                "status", exec.getStatus().toString(),
                "exitCode", exec.getExitStatus().getExitCode(),
                "summary", exec.getStepExecutions().stream()
                        .findFirst()
                        .map(se -> se.getExecutionContext().getString("summary", ""))
                        .orElse(""));
    }
}
