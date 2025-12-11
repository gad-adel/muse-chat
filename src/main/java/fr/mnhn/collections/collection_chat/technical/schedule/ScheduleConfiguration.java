package fr.mnhn.collections.collection_chat.technical.schedule;

import fr.mnhn.collections.collection_chat.business.service.ChatEmailNotificationService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
@AllArgsConstructor
@Slf4j
public class ScheduleConfiguration {

    private final ChatEmailNotificationService chatEmailNotificationService;

    @Scheduled(cron = "${task.send-email-notification.cron}")
    public void schedulesSendEmailNotification() {
        log.info("Sending email notification");
        chatEmailNotificationService.sendEmailNotification();
    }
}