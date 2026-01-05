package com.codzs.repository;

import org.springframework.cloud.config.environment.Environment;
import org.springframework.cloud.config.environment.PropertySource;
import org.springframework.cloud.config.server.environment.MongoDbEnvironmentProperties;
import org.springframework.cloud.config.server.environment.MongoDbEnvironmentRepository;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import com.codzs.context.FilterContext;

import java.util.*;

@Component
public class CustomMongoEnvironmentRepository extends MongoDbEnvironmentRepository {

    private final MongoTemplate mongoTemplate;

    public CustomMongoEnvironmentRepository(MongoTemplate mongoTemplate, MongoDbEnvironmentProperties properties) {
        super(mongoTemplate, properties);
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Environment findOne(String application, String profile, String label) {
        // Return empty environment - this repository only adds property sources, doesn't replace
        Environment environment = new Environment(application, profile, label);
        
        try {
            // Query for documents matching application and profile
            Query query = new Query();
            query.addCriteria(Criteria.where("application").is(application))
                 .addCriteria(Criteria.where("profile").is(profile));
            
            // Apply filter on label field if filter is present in ThreadLocal
            if (FilterContext.hasFilter()) {
                String filterString = FilterContext.getFilter();
                String[] filters = filterString.split(",");
                
                if (filters.length == 1) {
                    // Single filter - simple criteria
                    String filter = filters[0].trim();
                    query.addCriteria(Criteria.where("label").regex("^" + filter + "$", "i"));
                } else {
                    // Multiple filters - OR condition
                    List<Criteria> labelCriteria = new ArrayList<>();
                    for (String filter : filters) {
                        String trimmedFilter = filter.trim();
                        if (!trimmedFilter.isEmpty()) {
                            labelCriteria.add(Criteria.where("label").regex("^" + trimmedFilter + "$", "i"));
                        }
                    }
                    // Apply OR condition for multiple filters
                    if (!labelCriteria.isEmpty()) {
                        query.addCriteria(new Criteria().orOperator(labelCriteria.toArray(new Criteria[0])));
                    }
                }
            }
            
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> paramDocuments = (List<Map<String, Object>>) (List<?>) mongoTemplate.find(query, Map.class, "param");
            
            if (!paramDocuments.isEmpty()) {
                Map<String, Object> properties = new HashMap<>();
                
                for (Map<String, Object> doc : paramDocuments) {
                    String key = (String) doc.get("key");
                    Object value = doc.get("value");
                    String type = (String) doc.get("type");
                    
                    if (key != null && value != null) {
                        // No filter, include all properties
                        properties.put(key, value);
                    }
                }
                
                if (!properties.isEmpty()) {
                    PropertySource propertySource = new PropertySource(
                        "mongodb-param-" + application + "-" + profile, 
                        properties
                    );
                    environment.add(propertySource);
                }
            }
        } catch (Exception e) {
            // Log error but don't fail - let other repositories handle it
            System.err.println("Error reading from MongoDB param collection: " + e.getMessage());
        }
        
        return environment;
    }
    
    @Override
    public int getOrder() {
        return 1; // Medium priority - after git (1) but before default repos
    }
    
    @SuppressWarnings("unchecked")
    private void flattenJsonToProperties(String prefix, Object value, Map<String, Object> properties) {
        if (value instanceof Map) {
            Map<String, Object> map = (Map<String, Object>) value;
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                String key = prefix + "." + entry.getKey();
                Object val = entry.getValue();
                
                if (val instanceof Map || val instanceof List) {
                    flattenJsonToProperties(key, val, properties);
                } else {
                    properties.put(key, val);
                }
            }
        } else if (value instanceof List) {
            List<Object> list = (List<Object>) value;
            for (int i = 0; i < list.size(); i++) {
                String key = prefix + "[" + i + "]";
                Object val = list.get(i);
                
                if (val instanceof Map || val instanceof List) {
                    flattenJsonToProperties(key, val, properties);
                } else {
                    properties.put(key, val);
                }
            }
        } else {
            properties.put(prefix, value);
        }
    }
}