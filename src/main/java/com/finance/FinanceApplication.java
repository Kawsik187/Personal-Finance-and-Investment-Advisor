package com.finance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

@SpringBootApplication
@ComponentScan(excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com\\.finance\\.ui\\..*"))
public class FinanceApplication {

    public static void main(String[] args) {
        System.out.println("Starting FinanceAdvisor Web Server...");
        SpringApplication.run(FinanceApplication.class, args);
    }
}
