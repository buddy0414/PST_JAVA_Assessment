package com.carprocessor.output;

import com.carprocessor.model.Car;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Formats car data as JSON
 */
public class JsonOutputFormatter implements OutputFormatter {
    private static final Logger logger = LoggerFactory.getLogger(JsonOutputFormatter.class);
    
    private final ObjectMapper objectMapper;
    
    public JsonOutputFormatter() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }
    
    @Override
    public String format(List<Car> cars) {
        try {
            Map<String, Object> result = new HashMap<>();
            result.put("cars", cars);
            result.put("total", cars.size());
            result.put("format", "json");
            
            return objectMapper.writeValueAsString(result);
        } catch (Exception e) {
            logger.error("Error formatting cars as JSON", e);
            return String.format("{\"error\": \"Failed to format as JSON: %s\", \"total\": 0}", 
                               e.getMessage());
        }
    }
    
    @Override
    public String getFormatName() {
        return "JSON";
    }
} 