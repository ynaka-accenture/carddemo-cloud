package com.accenture.carddemo.batch;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Spring Batch job wiring. Each COBOL batch program is exposed as a one-step
 * job whose tasklet delegates to the corresponding transactional service.
 */
@Configuration
public class BatchConfig {

    public static final String INTEREST_JOB = "interestCalculationJob";
    public static final String POSTING_JOB = "transactionPostingJob";

    // ----- Interest calculation (CBACT04C) -----

    @Bean
    public Tasklet interestTasklet(InterestCalculationService service) {
        return (contribution, chunkContext) -> {
            InterestCalculationService.Summary s = service.run();
            chunkContext.getStepContext().getStepExecution()
                    .getExecutionContext().put("summary", s.toString());
            return RepeatStatus.FINISHED;
        };
    }

    @Bean
    public Step interestStep(JobRepository jobRepository,
                             PlatformTransactionManager txManager,
                             Tasklet interestTasklet) {
        return new StepBuilder("interestStep", jobRepository)
                .tasklet(interestTasklet, txManager)
                .build();
    }

    @Bean
    public Job interestCalculationJob(JobRepository jobRepository, Step interestStep) {
        return new JobBuilder(INTEREST_JOB, jobRepository)
                .start(interestStep)
                .build();
    }

    // ----- Transaction posting (CBTRN02C) -----

    @Bean
    public Tasklet postingTasklet(TransactionPostingService service) {
        return (contribution, chunkContext) -> {
            TransactionPostingService.Summary s = service.run();
            chunkContext.getStepContext().getStepExecution()
                    .getExecutionContext().put("summary", s.toString());
            return RepeatStatus.FINISHED;
        };
    }

    @Bean
    public Step postingStep(JobRepository jobRepository,
                            PlatformTransactionManager txManager,
                            Tasklet postingTasklet) {
        return new StepBuilder("postingStep", jobRepository)
                .tasklet(postingTasklet, txManager)
                .build();
    }

    @Bean
    public Job transactionPostingJob(JobRepository jobRepository, Step postingStep) {
        return new JobBuilder(POSTING_JOB, jobRepository)
                .start(postingStep)
                .build();
    }
}
