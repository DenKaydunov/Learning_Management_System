package com.github.denkaydunov.course.service;

import io.mailtrap.client.MailtrapClient;
import io.mailtrap.model.request.emails.Address;
import io.mailtrap.model.request.emails.MailtrapMail;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailService {

  private final MailtrapClient mailtrapClient;

  @Async("emailExecutor")
  public void sendEmail (String recipientEmail, String message) {
    log.info("Sending email to {} (Thread: {})",
        recipientEmail, Thread.currentThread().getName());
    final MailtrapMail mail = MailtrapMail.builder()
        .from(new Address("hello@learning-management.com", "Learning Management System"))
        .to(List.of(new Address(recipientEmail)))
        .subject("Learning Management System")
        .text(message)
        .category("Notification")
        .build();

    try {
      log.info(mailtrapClient.send(mail).toString());
      log.info("Email sent successfully to {}", recipientEmail);
    } catch (Exception e) {
      Thread.currentThread().interrupt();
      log.error("Failed to send email to {}: {}", recipientEmail, e.getMessage());
    }
  }
}