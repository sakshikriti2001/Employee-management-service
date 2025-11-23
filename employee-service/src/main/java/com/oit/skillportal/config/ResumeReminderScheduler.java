package com.oit.skillportal.config;

import com.oit.skillportal.service.UploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDateTime;


@Component
@RequiredArgsConstructor
@Slf4j
@Profile("!dev")  // runs in all profiles except "dev"
public class ResumeReminderScheduler {

    private final UploadService resumeService;

    // Runs every day at 10:00 AM Asia/Kolkata
    @Scheduled(cron = "0 0 10 * * ?", zone = "Asia/Kolkata")
    @SchedulerLock(name = "resumeReminderJob", lockAtMostFor = "30m", lockAtLeastFor = "5m")
    public void sendResumeReminders() {
        log.info("************************* Scheduler started at {} ****************************", LocalDateTime.now());

        try {
            resumeService.processResumeReminderCycle();
            log.info("Resume reminder process completed successfully.");
        } catch (Exception e) {
            log.error("Failed to process resume reminders", e);
        }

        log.info("************************* Scheduler finished at {} ****************************", LocalDateTime.now());
    }

}
