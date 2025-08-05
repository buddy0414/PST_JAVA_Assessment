package com.carprocessor.sort;

import com.carprocessor.model.Car;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Provides sorting capabilities for car data
 */
public class CarSorter {
    private static final Logger logger = LoggerFactory.getLogger(CarSorter.class);

    /**
     * Sort cars by release year (latest to oldest)
     * 
     * @param cars list of cars to sort
     * @return sorted list of cars
     */
    public List<Car> sortByReleaseYear(List<Car> cars) {
        logger.info("Sorting {} cars by release year (latest to oldest)", cars.size());
        
        return cars.stream()
            .sorted(Comparator.comparing(Car::getReleaseYear, Comparator.reverseOrder())
                    .thenComparing(car -> car.getReleaseDate() != null ? car.getReleaseDate() : java.time.LocalDate.MIN, 
                                 Comparator.reverseOrder()))
            .collect(Collectors.toList());
    }

    /**
     * Sort cars by price (highest to lowest)
     * 
     * @param cars list of cars to sort
     * @param currency currency to use for price comparison (null for base currency)
     * @return sorted list of cars
     */
    public List<Car> sortByPrice(List<Car> cars, String currency) {
        logger.info("Sorting {} cars by price (highest to lowest) in currency: {}", 
                   cars.size(), currency != null ? currency : "base");
        
        return cars.stream()
            .sorted((car1, car2) -> {
                BigDecimal price1 = getCarPriceInCurrency(car1, currency);
                BigDecimal price2 = getCarPriceInCurrency(car2, currency);
                
                // Handle null prices
                if (price1 == null && price2 == null) return 0;
                if (price1 == null) return 1; // Put nulls at the end
                if (price2 == null) return -1;
                
                return price2.compareTo(price1); // Reverse order (highest to lowest)
            })
            .collect(Collectors.toList());
    }

    /**
     * Sort cars by type and currency (for optional currency-based sorting feature)
     * SUVs sorted in EUR, Sedans sorted in JPY, Trucks sorted in USD
     * 
     * @param cars list of cars to sort
     * @return sorted list of cars
     */
    public List<Car> sortByTypeAndCurrency(List<Car> cars) {
        logger.info("Sorting {} cars by type and their respective currencies", cars.size());
        
        return cars.stream()
            .sorted((car1, car2) -> {
                String currency1 = getCurrencyForType(car1.getType());
                String currency2 = getCurrencyForType(car2.getType());
                
                BigDecimal price1 = getCarPriceInCurrency(car1, currency1);
                BigDecimal price2 = getCarPriceInCurrency(car2, currency2);
                
                // First, sort by type priority (SUV, Sedan, Truck)
                int typePriority1 = getTypePriority(car1.getType());
                int typePriority2 = getTypePriority(car2.getType());
                
                if (typePriority1 != typePriority2) {
                    return Integer.compare(typePriority1, typePriority2);
                }
                
                // Then by price within the same type (highest to lowest)
                if (price1 == null && price2 == null) return 0;
                if (price1 == null) return 1;
                if (price2 == null) return -1;
                
                return price2.compareTo(price1);
            })
            .collect(Collectors.toList());
    }

    /**
     * Sort cars by multiple criteria
     * 
     * @param cars list of cars to sort
     * @param criteria sort criteria
     * @return sorted list of cars
     */
    public List<Car> sortByCriteria(List<Car> cars, SortCriteria criteria) {
        logger.info("Sorting cars by criteria: {}", criteria);
        
        List<Car> result = cars;
        
        switch (criteria.getPrimarySortField()) {
            case RELEASE_YEAR:
                result = sortByReleaseYear(result);
                break;
            case PRICE:
                result = sortByPrice(result, criteria.getCurrency());
                break;
            case TYPE_AND_CURRENCY:
                result = sortByTypeAndCurrency(result);
                break;
            case BRAND:
                result = sortByBrand(result);
                break;
            case TYPE:
                result = sortByType(result);
                break;
            default:
                logger.warn("Unknown sort field: {}", criteria.getPrimarySortField());
                break;
        }
        
        return result;
    }

    /**
     * Sort cars by brand alphabetically
     * 
     * @param cars list of cars to sort
     * @return sorted list of cars
     */
    public List<Car> sortByBrand(List<Car> cars) {
        logger.info("Sorting {} cars by brand alphabetically", cars.size());
        
        return cars.stream()
            .sorted(Comparator.comparing(car -> car.getBrand() != null ? car.getBrand() : ""))
            .collect(Collectors.toList());
    }

    /**
     * Sort cars by type
     * 
     * @param cars list of cars to sort
     * @return sorted list of cars
     */
    public List<Car> sortByType(List<Car> cars) {
        logger.info("Sorting {} cars by type", cars.size());
        
        return cars.stream()
            .sorted(Comparator.comparing(car -> getTypePriority(car.getType())))
            .collect(Collectors.toList());
    }

    private BigDecimal getCarPriceInCurrency(Car car, String currency) {
        if (currency == null || currency.trim().isEmpty()) {
            return car.getBasePrice();
        }
        
        return car.getPriceInCurrency(currency.trim().toUpperCase());
    }

    private String getCurrencyForType(String type) {
        if (type == null) return "USD";
        
        switch (type.toUpperCase()) {
            case "SUV":
                return "EUR";
            case "SEDAN":
                return "JPY";
            case "TRUCK":
                return "USD";
            default:
                return "USD";
        }
    }

    private int getTypePriority(String type) {
        if (type == null) return 999;
        
        switch (type.toUpperCase()) {
            case "SUV":
                return 1;
            case "SEDAN":
                return 2;
            case "TRUCK":
                return 3;
            default:
                return 999;
        }
    }
} 