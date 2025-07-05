package com.codzs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

@SpringBootApplication
@EnableConfigServer
@ComponentScan(excludeFilters = @ComponentScan.Filter(
    type = FilterType.REGEX,
    pattern = "com\\.codzs\\.exception\\.advice\\..*"
))
public class Application {
	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}
}
