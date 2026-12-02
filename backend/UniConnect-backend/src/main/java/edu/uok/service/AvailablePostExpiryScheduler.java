package edu.uok.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Periodically transitions expired availability posts to {@code CLOSED}.
 */
@Component
@RequiredArgsConstructor
public class AvailablePostExpiryScheduler {

    private final AvailablePostService availablePostService;

    @Scheduled(cron = "0 0 * * * *")
    public void closeExpiredPosts() {
        availablePostService.closeExpiredPosts();
    }
}
