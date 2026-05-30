package com.xdinglu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class XdingluApplication {
    public static void main(String[] args) {
        SpringApplication.run(XdingluApplication.class, args);
    }
}
