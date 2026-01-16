package com.github.denkaydunov.course.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {

    @Async("emailExecutor")
    public void sendEmail(String recipient, String courseTitle) {
        log.info("Sending email to {} for course {} (Thread: {})", 
                 recipient, courseTitle, Thread.currentThread().getName());
        
        try {
            // Имитация отправки письма
            Thread.sleep(2000); 
            log.info("Email sent successfully to {}", recipient);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Email sending failed for {}", recipient);
        }
    }
}