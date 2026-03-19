package com.aidevplatform.api;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@ComponentScan(basePackages = "com.aidevplatform")
@MapperScan("com.aidevplatform.domain.repository")
public class AiDevPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiDevPlatformApplication.class, args);
    }
}
