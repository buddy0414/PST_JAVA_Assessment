package com.carprocessor.filter;

import com.carprocessor.model.Car;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Provides filtering capabilities for car data
 */
public class CarFilter {
    private static final Logger logger = LoggerFactory.getLogger(CarFilter.class);
    
    private static final DateTimeFormatter[] DATE_FORMATTERS = {
        DateTimeFormatter.ofPattern("yyyy-MM-dd"),
        DateTimeFormatter.ofPattern("yyyy,dd,MM"),
        DateTimeFormatter.ofPattern("MM/dd/yyyy")
    };

    /**
     * Filter cars by brand and price range
     * 
     * @param cars list of cars to filter
     * @param brand brand name to filter by
     * @param minPrice minimum price (can be null)
     * @param maxPrice maximum price (can be null)
     * @param currency currency for price comparison (defaults to base currency)
     * @return filtered list of cars
     */
    public List<Car> filterByBrandAndPrice(List<Car> cars, String brand, 
                                         BigDecimal minPrice, BigDecimal maxPrice, 
                                         String currency) {
        logger.info("Filtering cars by brand '{}' and price range [{}, {}] in {}", 
                   brand, minPrice, maxPrice, currency);
        
        Predicate<Car> filter = car -> {
            // Check brand
            if (brand != null && !brand.trim().isEmpty()) {
                String carBrand = car.getBrand();
                if (carBrand == null || !carBrand.equalsIgnoreCase(brand.trim())) {
                    return false;
                }
            }
            
            // Check price range
            if (minPrice != null || maxPrice != null) {
                BigDecimal carPrice = getCarPriceInCurrency(car, currency);
                if (carPrice == null) {
                    return false;
                }
                
                if (minPrice != null && carPrice.compareTo(minPrice) < 0) {
                    return false;
                }
                
                if (maxPrice != null && carPrice.compareTo(maxPrice) > 0) {
                    return false;
                }
            }
            
            return true;
        };
        
        List<Car> filtered = cars.stream().filter(filter).collect(Collectors.toList());
        logger.info("Found {} cars matching brand and price criteria", filtered.size());
        return filtered;
    }

    /**
     * Filter cars by brand and release date range
     * 
     * @param cars list of cars to filter
     * @param brand brand name to filter by
     * @param fromDate start date (can be null)
     * @param toDate end date (can be null)
     * @return filtered list of cars
     */
    public List<Car> filterByBrandAndDate(List<Car> cars, String brand, 
                                        LocalDate fromDate, LocalDate toDate) {
        logger.info("Filtering cars by brand '{}' and date range [{}, {}]", 
                   brand, fromDate, toDate);
        
        Predicate<Car> filter = car -> {
            // Check brand
            if (brand != null && !brand.trim().isEmpty()) {
                String carBrand = car.getBrand();
                if (carBrand == null || !carBrand.equalsIgnoreCase(brand.trim())) {
                    return false;
                }
            }
            
            // Check date range
            if (fromDate != null || toDate != null) {
                LocalDate carDate = car.getReleaseDate();
                if (carDate == null) {
                    return false;
                }
                
                if (fromDate != null && carDate.isBefore(fromDate)) {
                    return false;
                }
                
                if (toDate != null && carDate.isAfter(toDate)) {
                    return false;
                }
            }
            
            return true;
        };
        
        List<Car> filtered = cars.stream().filter(filter).collect(Collectors.toList());
        logger.info("Found {} cars matching brand and date criteria", filtered.size());
        return filtered;
    }

    /**
     * Filter cars by brand and release date range (with string date parsing)
     * 
     * @param cars list of cars to filter
     * @param brand brand name to filter by
     * @param fromDateStr start date string (can be null)
     * @param toDateStr end date string (can be null)
     * @return filtered list of cars
     */
    public List<Car> filterByBrandAndDate(List<Car> cars, String brand, 
                                        String fromDateStr, String toDateStr) {
        LocalDate fromDate = parseDate(fromDateStr);
        LocalDate toDate = parseDate(toDateStr);
        
        return filterByBrandAndDate(cars, brand, fromDate, toDate);
    }

    /**
     * Filter cars by type
     * 
     * @param cars list of cars to filter
     * @param type car type (SUV, Sedan, Truck)
     * @return filtered list of cars
     */
    public List<Car> filterByType(List<Car> cars, String type) {
        logger.info("Filtering cars by type '{}'", type);
        
        if (type == null || type.trim().isEmpty()) {
            return cars;
        }
        
        List<Car> filtered = cars.stream()
            .filter(car -> type.equalsIgnoreCase(car.getType()))
            .collect(Collectors.toList());
        
        logger.info("Found {} cars of type '{}'", filtered.size(), type);
        return filtered;
    }

    /**
     * Filter cars by multiple criteria
     * 
     * @param cars list of cars to filter
     * @param criteria filter criteria
     * @return filtered list of cars
     */
    public List<Car> filterByCriteria(List<Car> cars, FilterCriteria criteria) {
        logger.info("Applying filter criteria: {}", criteria);
        
        List<Car> result = cars;
        
        // Apply brand filter
        if (criteria.getBrand() != null && !criteria.getBrand().trim().isEmpty()) {
            result = result.stream()
                .filter(car -> criteria.getBrand().equalsIgnoreCase(car.getBrand()))
                .collect(Collectors.toList());
        }
        
        // Apply type filter
        if (criteria.getType() != null && !criteria.getType().trim().isEmpty()) {
            result = result.stream()
                .filter(car -> criteria.getType().equalsIgnoreCase(car.getType()))
                .collect(Collectors.toList());
        }
        
        // Apply price filter
        if (criteria.getMinPrice() != null || criteria.getMaxPrice() != null) {
            result = result.stream()
                .filter(car -> {
                    BigDecimal price = getCarPriceInCurrency(car, criteria.getCurrency());
                    if (price == null) return false;
                    
                    if (criteria.getMinPrice() != null && price.compareTo(criteria.getMinPrice()) < 0) {
                        return false;
                    }
                    
                    if (criteria.getMaxPrice() != null && price.compareTo(criteria.getMaxPrice()) > 0) {
                        return false;
                    }
                    
                    return true;
                })
                .collect(Collectors.toList());
        }
        
        // Apply date filter
        if (criteria.getFromDate() != null || criteria.getToDate() != null) {
            result = result.stream()
                .filter(car -> {
                    LocalDate carDate = car.getReleaseDate();
                    if (carDate == null) return false;
                    
                    if (criteria.getFromDate() != null && carDate.isBefore(criteria.getFromDate())) {
                        return false;
                    }
                    
                    if (criteria.getToDate() != null && carDate.isAfter(criteria.getToDate())) {
                        return false;
                    }
                    
                    return true;
                })
                .collect(Collectors.toList());
        }
        
        logger.info("Filter result: {} cars match the criteria", result.size());
        return result;
    }

    private BigDecimal getCarPriceInCurrency(Car car, String currency) {
        if (currency == null || currency.trim().isEmpty()) {
            return car.getBasePrice();
        }
        
        return car.getPriceInCurrency(currency.trim().toUpperCase());
    }

    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        
        for (DateTimeFormatter formatter : DATE_FORMATTERS) {
            try {
                return LocalDate.parse(dateStr.trim(), formatter);
            } catch (DateTimeParseException e) {
                // Try next formatter
            }
        }
        
        logger.warn("Could not parse date: {}", dateStr);
        return null;
    }
} 