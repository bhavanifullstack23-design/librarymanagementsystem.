package com.library.scheduler;

import com.library.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OverdueCheckScheduler {

    private final TransactionService transactionService;

    /**
     * Runs every day at midnight to mark overdue transactions
     */
    @Scheduled(cron = "0 0 0 * * *")
    public void checkAndMarkOverdueTransactions() {
        log.info("Running overdue transaction check...");
        transactionService.markOverdueTransactions();
        log.info("Overdue transaction check completed.");
    }
}
