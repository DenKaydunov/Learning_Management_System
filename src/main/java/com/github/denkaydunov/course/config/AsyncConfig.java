package com.github.denkaydunov.course.config;

import java.util.concurrent.Executor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean(name = "emailExecutor")
    public Executor emailExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);   // Минимальное количество живых потоков
        executor.setMaxPoolSize(10);  // Максимальное количество потоков
        executor.setQueueCapacity(100); // Очередь для задач, если все потоки заняты
        executor.setThreadNamePrefix("EmailThread-");
        executor.initialize();
        return executor;
    }
}