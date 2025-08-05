package com.carprocessor.output;

import com.carprocessor.model.Car;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Formats car data as a console-friendly table
 */
public class TableOutputFormatter implements OutputFormatter {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    @Override
    public String format(List<Car> cars) {
        if (cars == null || cars.isEmpty()) {
            return "No cars found.\n";
        }
        
        StringBuilder sb = new StringBuilder();
        
        // Table header
        sb.append("+").append("-".repeat(80)).append("+\n");
        sb.append(String.format("| %-15s | %-12s | %-8s | %-12s | %-10s | %-12s |\n",
                "Brand", "Model", "Type", "Release Date", "Price", "Currency"));
        sb.append("+").append("-".repeat(80)).append("+\n");
        
        // Table rows
        for (Car car : cars) {
            String brand = truncate(car.getBrand(), 15);
            String model = truncate(car.getModel(), 12);
            String type = truncate(car.getType(), 8);
            String releaseDate = car.getReleaseDate() != null ? 
                car.getReleaseDate().format(DATE_FORMATTER) : "N/A";
            String price = formatPrice(car.getBasePrice());
            String currency = car.getBaseCurrency() != null ? car.getBaseCurrency() : "N/A";
            
            sb.append(String.format("| %-15s | %-12s | %-8s | %-12s | %-10s | %-12s |\n",
                    brand, model, type, releaseDate, price, currency));
        }
        
        sb.append("+").append("-".repeat(80)).append("+\n");
        sb.append(String.format("Total cars: %d\n", cars.size()));
        
        return sb.toString();
    }
    
    @Override
    public String getFormatName() {
        return "Table";
    }
    
    private String truncate(String str, int maxLength) {
        if (str == null) return "N/A";
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength - 3) + "...";
    }
    
    private String formatPrice(BigDecimal price) {
        if (price == null) return "N/A";
        return String.format("%.2f", price);
    }
} 