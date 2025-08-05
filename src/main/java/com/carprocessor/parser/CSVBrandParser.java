package com.carprocessor.parser;

import com.carprocessor.model.Brand;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Parser for CSV files containing brand information
 */
public class CSVBrandParser {
    private static final Logger logger = LoggerFactory.getLogger(CSVBrandParser.class);
    
    private static final DateTimeFormatter[] DATE_FORMATTERS = {
        DateTimeFormatter.ofPattern("MM/dd/yyyy"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd"),
        DateTimeFormatter.ofPattern("yyyy,dd,MM")
    };

    /**
     * Parse brands from a CSV file
     * 
     * @param filePath path to the CSV file
     * @return list of parsed brands
     * @throws IOException if file cannot be read
     * @throws IllegalArgumentException if file format is invalid
     */
    public List<Brand> parseBrands(String filePath) throws IOException {
        List<Brand> brands = new ArrayList<>();
        
        logger.info("Parsing CSV file: {}", filePath);
        
        try (CSVReader csvReader = new CSVReader(new FileReader(filePath))) {
            List<String[]> records = csvReader.readAll();
            
            if (records.isEmpty()) {
                throw new IllegalArgumentException("CSV file is empty: " + filePath);
            }
            
            // Skip header row if present
            int startIndex = 0;
            String[] firstRow = records.get(0);
            if (isHeaderRow(firstRow)) {
                startIndex = 1;
                logger.debug("Detected header row, skipping: {}", String.join(",", firstRow));
            }
            
            for (int i = startIndex; i < records.size(); i++) {
                String[] record = records.get(i);
                try {
                    Brand brand = parseBrandRecord(record, i + 1);
                    if (brand != null) {
                        brands.add(brand);
                    }
                } catch (Exception e) {
                    logger.warn("Skipping invalid record at line {}: {} - {}", 
                               i + 1, String.join(",", record), e.getMessage());
                }
            }
            
        } catch (CsvException e) {
            throw new IOException("Error parsing CSV file: " + filePath, e);
        }
        
        logger.info("Successfully parsed {} brands from {}", brands.size(), filePath);
        return brands;
    }

    private boolean isHeaderRow(String[] row) {
        if (row.length < 2) return false;
        
        String firstCol = row[0].toLowerCase().trim();
        String secondCol = row[1].toLowerCase().trim();
        
        return (firstCol.contains("brand") || firstCol.contains("name")) &&
               (secondCol.contains("date") || secondCol.contains("release"));
    }

    private Brand parseBrandRecord(String[] record, int lineNumber) {
        if (record.length < 2) {
            throw new IllegalArgumentException("Record must have at least 2 columns (brand, date)");
        }
        
        String brandName = record[0].trim().replaceAll("^\"|\"$", ""); // Remove quotes
        String dateStr = record[1].trim().replaceAll("^\"|\"$", ""); // Remove quotes
        
        if (brandName.isEmpty()) {
            throw new IllegalArgumentException("Brand name cannot be empty");
        }
        
        LocalDate releaseDate = parseDate(dateStr);
        if (releaseDate == null) {
            throw new IllegalArgumentException("Invalid date format: " + dateStr);
        }
        
        return new Brand(brandName, releaseDate);
    }

    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        
        for (DateTimeFormatter formatter : DATE_FORMATTERS) {
            try {
                return LocalDate.parse(dateStr, formatter);
            } catch (DateTimeParseException e) {
                // Try next formatter
            }
        }
        
        logger.warn("Could not parse date: {}", dateStr);
        return null;
    }
} 