package com.carprocessor.output;

import com.carprocessor.model.Car;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.output.Format;
import org.jdom2.output.XMLOutputter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Formats car data as XML
 */
public class XmlOutputFormatter implements OutputFormatter {
    private static final Logger logger = LoggerFactory.getLogger(XmlOutputFormatter.class);
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    @Override
    public String format(List<Car> cars) {
        try {
            Element rootElement = new Element("cars");
            rootElement.setAttribute("total", String.valueOf(cars.size()));
            rootElement.setAttribute("format", "xml");
            
            for (Car car : cars) {
                Element carElement = createCarElement(car);
                rootElement.addContent(carElement);
            }
            
            Document document = new Document(rootElement);
            XMLOutputter xmlOutputter = new XMLOutputter(Format.getPrettyFormat());
            return xmlOutputter.outputString(document);
            
        } catch (Exception e) {
            logger.error("Error formatting cars as XML", e);
            return String.format("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                               "<error>Failed to format as XML: %s</error>", e.getMessage());
        }
    }
    
    @Override
    public String getFormatName() {
        return "XML";
    }
    
    private Element createCarElement(Car car) {
        Element carElement = new Element("car");
        
        // Add brand
        if (car.getBrand() != null) {
            carElement.addContent(new Element("brand").setText(car.getBrand()));
        }
        
        // Add model
        if (car.getModel() != null) {
            carElement.addContent(new Element("model").setText(car.getModel()));
        }
        
        // Add type
        if (car.getType() != null) {
            carElement.addContent(new Element("type").setText(car.getType()));
        }
        
        // Add release date
        if (car.getReleaseDate() != null) {
            carElement.addContent(new Element("releaseDate")
                .setText(car.getReleaseDate().format(DATE_FORMATTER)));
        }
        
        // Add base price
        if (car.getBasePrice() != null) {
            Element priceElement = new Element("price");
            priceElement.setText(car.getBasePrice().toString());
            if (car.getBaseCurrency() != null) {
                priceElement.setAttribute("currency", car.getBaseCurrency());
            }
            carElement.addContent(priceElement);
        }
        
        // Add additional prices
        if (car.getPrices() != null && !car.getPrices().isEmpty()) {
            Element pricesElement = new Element("prices");
            for (Map.Entry<String, BigDecimal> entry : car.getPrices().entrySet()) {
                // Skip base currency if already added above
                if (car.getBaseCurrency() != null && car.getBaseCurrency().equals(entry.getKey())) {
                    continue;
                }
                
                Element additionalPriceElement = new Element("price");
                additionalPriceElement.setText(entry.getValue().toString());
                additionalPriceElement.setAttribute("currency", entry.getKey());
                pricesElement.addContent(additionalPriceElement);
            }
            
            if (!pricesElement.getChildren().isEmpty()) {
                carElement.addContent(pricesElement);
            }
        }
        
        return carElement;
    }
} 