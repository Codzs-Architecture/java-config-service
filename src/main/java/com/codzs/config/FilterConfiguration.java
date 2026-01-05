package com.codzs.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FilterConfiguration {

    @Bean
    public FilterRegistrationBean<LabelProcessingFilter> labelProcessingFilter() {
        FilterRegistrationBean<LabelProcessingFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new LabelProcessingFilter());
        registration.addUrlPatterns("/*");
        registration.setOrder(1);
        registration.setName("labelProcessingFilter");
        System.out.println("Registering LabelProcessingFilter with FilterRegistrationBean");
        return registration;
    }
}