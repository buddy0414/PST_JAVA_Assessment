package com.carprocessor.parser;

import com.carprocessor.model.Brand;
import com.carprocessor.model.Car;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Utility class to merge car data from XML with brand data from CSV
 */
public class DataMerger {
    private static final Logger logger = LoggerFactory.getLogger(DataMerger.class);

    /**
     * Merge car data with brand data
     * 
     * @param cars list of cars from XML
     * @param brands list of brands from CSV
     * @return merged list of cars with brand and release date information
     */
    public List<Car> mergeData(List<Car> cars, List<Brand> brands) {
        logger.info("Merging {} cars with {} brands", cars.size(), brands.size());
        
        // Create a map of brand name to brand for quick lookup
        Map<String, Brand> brandMap = brands.stream()
            .collect(Collectors.toMap(
                Brand::getName, 
                brand -> brand,
                (existing, replacement) -> existing // Keep first occurrence in case of duplicates
            ));
        
        List<Car> mergedCars = new ArrayList<>();
        
        for (Car car : cars) {
            Car mergedCar = new Car();
            
            // Copy all properties from original car
            mergedCar.setModel(car.getModel());
            mergedCar.setType(car.getType());
            mergedCar.setBasePrice(car.getBasePrice());
            mergedCar.setBaseCurrency(car.getBaseCurrency());
            mergedCar.setPrices(car.getPrices());
            
            // Determine brand from model
            String brandName = XMLCarParser.getBrandFromModel(car.getModel());
            mergedCar.setBrand(brandName);
            
            // Look up brand information
            Brand brand = brandMap.get(brandName);
            if (brand != null) {
                mergedCar.setReleaseDate(brand.getReleaseDate());
                logger.debug("Merged car {} with brand {} (release: {})", 
                           car.getModel(), brandName, brand.getReleaseDate());
            } else {
                logger.debug("No brand data found for car model: {} (mapped to brand: {})", 
                           car.getModel(), brandName);
            }
            
            mergedCars.add(mergedCar);
        }
        
        logger.info("Successfully merged data for {} cars", mergedCars.size());
        return mergedCars;
    }

    /**
     * Create cars from brand data only (when no XML data is available)
     * 
     * @param brands list of brands
     * @return list of cars with brand and release date information
     */
    public List<Car> createCarsFromBrands(List<Brand> brands) {
        logger.info("Creating {} cars from brand data only", brands.size());
        
        return brands.stream()
            .map(brand -> {
                Car car = new Car();
                car.setBrand(brand.getName());
                car.setReleaseDate(brand.getReleaseDate());
                return car;
            })
            .collect(Collectors.toList());
    }

    /**
     * Add brand information to existing cars (when no CSV data is available)
     * 
     * @param cars list of cars
     * @return list of cars with brand information inferred from model
     */
    public List<Car> addBrandInfoToCars(List<Car> cars) {
        logger.info("Adding brand information to {} cars", cars.size());
        
        return cars.stream()
            .map(car -> {
                Car enhancedCar = new Car();
                enhancedCar.setModel(car.getModel());
                enhancedCar.setType(car.getType());
                enhancedCar.setBasePrice(car.getBasePrice());
                enhancedCar.setBaseCurrency(car.getBaseCurrency());
                enhancedCar.setPrices(car.getPrices());
                enhancedCar.setReleaseDate(car.getReleaseDate());
                
                // Infer brand from model
                String brandName = XMLCarParser.getBrandFromModel(car.getModel());
                enhancedCar.setBrand(brandName);
                
                return enhancedCar;
            })
            .collect(Collectors.toList());
    }
} 