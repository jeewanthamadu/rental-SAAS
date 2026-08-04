package com.example.springproject.service;

import com.example.springproject.model.AppSettings;
import com.example.springproject.model.NotificationMessage;
import com.example.springproject.repository.AppSettingsRepository;
import com.example.springproject.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;
    private final AppSettingsRepository appSettingsRepository;

    public NotificationService(NotificationRepository notificationRepository,
                               AppSettingsRepository appSettingsRepository) {
        this.notificationRepository = notificationRepository;
        this.appSettingsRepository = appSettingsRepository;
    }

    public void notify(String recipient, String subject, String body) {
        NotificationMessage msg = new NotificationMessage();
        msg.setRecipient(recipient != null ? recipient : "ops@drivelane.app");
        msg.setSubject(subject);
        msg.setBody(body);
        msg.setChannel("EMAIL");

        boolean enabled = appSettingsRepository.findAll().stream()
                .findFirst()
                .map(s -> s.getEmailNotificationsEnabled() == null || s.getEmailNotificationsEnabled())
                .orElse(true);

        if (enabled) {
            // Production: wire JavaMailSender here. For sellable demo we queue + log.
            logger.info("[NOTIFY] to={} subject={} body={}", recipient, subject, body);
            msg.setStatus("Sent");
        } else {
            msg.setStatus("Queued");
        }
        notificationRepository.save(msg);
    }

    public AppSettings settings() {
        return appSettingsRepository.findAll().stream().findFirst().orElseGet(() -> {
            AppSettings s = new AppSettings();
            return appSettingsRepository.save(s);
        });
    }
}
