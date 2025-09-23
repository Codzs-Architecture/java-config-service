package com.codzs.controller;

import org.springframework.cloud.config.environment.Environment;
import org.springframework.cloud.config.server.environment.EnvironmentRepository;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.codzs.context.FilterContext;

@RestController
public class CustomEnvironmentController {

    private final EnvironmentRepository repository;

    public CustomEnvironmentController(EnvironmentRepository repository) {
        this.repository = repository;
    }
 
    @GetMapping(path = "/custom/{name}/{profiles:(?!.*\\b\\.(?:ya?ml|properties|json)\\b).*}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public Environment getEnvironmentWithFilter(
            @PathVariable("name") String name,
            @PathVariable("profiles") String profiles,
            @RequestParam(value = "label", required = false) String label,
            @RequestParam(value = "filter", required = false) String filter) {
        
        try {
            // Set filter in ThreadLocal for this request
            FilterContext.setFilter(filter);
            
            // Call the repository directly (same as default implementation)
            Environment environment = repository.findOne(name, profiles, label);
            
            return environment;
        } finally {
            // Always clear ThreadLocal to prevent memory leaks
            FilterContext.clearFilter();
        }
    }
}