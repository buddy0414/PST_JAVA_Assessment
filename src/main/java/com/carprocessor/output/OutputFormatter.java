package com.carprocessor.output;

import com.carprocessor.model.Car;

import java.util.List;

/**
 * Interface for different output formatters
 */
public interface OutputFormatter {
    
    /**
     * Format a list of cars into the desired output format
     * 
     * @param cars list of cars to format
     * @return formatted output as string
     */
    String format(List<Car> cars);
    
    /**
     * Get the name of this formatter
     * 
     * @return formatter name
     */
    String getFormatName();
} 