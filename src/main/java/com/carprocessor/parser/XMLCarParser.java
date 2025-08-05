package com.carprocessor.parser;

import com.carprocessor.model.Car;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.JDOMException;
import org.jdom2.input.SAXBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Parser for XML files containing car information
 */
public class XMLCarParser {
    private static final Logger logger = LoggerFactory.getLogger(XMLCarParser.class);

    /**
     * Parse cars from an XML file
     * 
     * @param filePath path to the XML file
     * @return list of parsed cars
     * @throws IOException if file cannot be read
     * @throws IllegalArgumentException if file format is invalid
     */
    public List<Car> parseCars(String filePath) throws IOException {
        List<Car> cars = new ArrayList<>();
        
        logger.info("Parsing XML file: {}", filePath);
        
        try {
            SAXBuilder saxBuilder = new SAXBuilder();
            Document document = saxBuilder.build(new File(filePath));
            Element rootElement = document.getRootElement();
            
            if (!"cars".equals(rootElement.getName())) {
                throw new IllegalArgumentException("Invalid XML format: root element must be 'cars'");
            }
            
            List<Element> carElements = rootElement.getChildren("car");
            
            for (int i = 0; i < carElements.size(); i++) {
                Element carElement = carElements.get(i);
                try {
                    Car car = parseCarElement(carElement, i + 1);
                    if (car != null) {
                        cars.add(car);
                    }
                } catch (Exception e) {
                    logger.warn("Skipping invalid car element at position {}: {}", 
                               i + 1, e.getMessage());
                }
            }
            
        } catch (JDOMException e) {
            throw new IOException("Error parsing XML file: " + filePath, e);
        }
        
        logger.info("Successfully parsed {} cars from {}", cars.size(), filePath);
        return cars;
    }

    private Car parseCarElement(Element carElement, int position) {
        Car car = new Car();
        
        // Parse type
        Element typeElement = carElement.getChild("type");
        if (typeElement != null) {
            car.setType(typeElement.getTextTrim());
        }
        
        // Parse model
        Element modelElement = carElement.getChild("model");
        if (modelElement != null) {
            car.setModel(modelElement.getTextTrim());
        }
        
        // Parse base price
        Element priceElement = carElement.getChild("price");
        if (priceElement != null) {
            String priceText = priceElement.getTextTrim();
            String currency = priceElement.getAttributeValue("currency", "USD");
            
            try {
                BigDecimal price = new BigDecimal(priceText);
                car.setBasePrice(price);
                car.setBaseCurrency(currency);
                car.addPrice(currency, price);
            } catch (NumberFormatException e) {
                logger.warn("Invalid price format at position {}: {}", position, priceText);
            }
        }
        
        // Parse additional prices
        Element pricesElement = carElement.getChild("prices");
        if (pricesElement != null) {
            List<Element> priceElements = pricesElement.getChildren("price");
            for (Element additionalPriceElement : priceElements) {
                String priceText = additionalPriceElement.getTextTrim();
                String currency = additionalPriceElement.getAttributeValue("currency");
                
                if (currency != null && !priceText.isEmpty()) {
                    try {
                        BigDecimal price = new BigDecimal(priceText);
                        car.addPrice(currency, price);
                    } catch (NumberFormatException e) {
                        logger.warn("Invalid additional price format at position {}: {} {}", 
                                   position, priceText, currency);
                    }
                }
            }
        }
        
        // Validate required fields
        if (car.getType() == null || car.getType().isEmpty()) {
            throw new IllegalArgumentException("Car type is required");
        }
        if (car.getModel() == null || car.getModel().isEmpty()) {
            throw new IllegalArgumentException("Car model is required");
        }
        if (car.getBasePrice() == null) {
            throw new IllegalArgumentException("Car base price is required");
        }
        
        return car;
    }

    /**
     * Merge car data with brand data based on model-to-brand mapping
     * This is a simplified mapping - in a real application, you might have
     * a more sophisticated mapping mechanism
     */
    public static String getBrandFromModel(String model) {
        if (model == null) return null;
        
        // Simple model-to-brand mapping
        model = model.toLowerCase();
        if (model.contains("rav4")) return "Toyota";
        if (model.contains("civic")) return "Honda";
        if (model.contains("f-150")) return "Ford";
        if (model.contains("model")) return "Tesla";
        if (model.contains("330i")) return "BMW";
        if (model.contains("q5")) return "Audi";
        if (model.contains("silverado")) return "Chevrolet";
        if (model.contains("c-class")) return "Mercedes-Benz";
        if (model.contains("rogue")) return "Nissan";
        if (model.contains("elantra")) return "Hyundai";
        
        return "Unknown";
    }
} 