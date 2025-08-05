package com.carprocessor.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Represents a car entity with all its properties
 */
public class Car {
    private String brand;
    private String model;
    private String type;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate releaseDate;
    
    private BigDecimal basePrice;
    private String baseCurrency;
    
    @JsonProperty("prices")
    private Map<String, BigDecimal> prices = new HashMap<>();

    public Car() {
    }

    public Car(String brand, String model, String type, LocalDate releaseDate, 
               BigDecimal basePrice, String baseCurrency) {
        this.brand = brand;
        this.model = model;
        this.type = type;
        this.releaseDate = releaseDate;
        this.basePrice = basePrice;
        this.baseCurrency = baseCurrency;
    }

    // Getters and Setters
    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    public String getBaseCurrency() {
        return baseCurrency;
    }

    public void setBaseCurrency(String baseCurrency) {
        this.baseCurrency = baseCurrency;
    }

    public Map<String, BigDecimal> getPrices() {
        return prices;
    }

    public void setPrices(Map<String, BigDecimal> prices) {
        this.prices = prices;
    }

    public void addPrice(String currency, BigDecimal price) {
        this.prices.put(currency, price);
    }

    public BigDecimal getPriceInCurrency(String currency) {
        return prices.getOrDefault(currency, basePrice);
    }

    public int getReleaseYear() {
        return releaseDate != null ? releaseDate.getYear() : 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Car car = (Car) o;
        return Objects.equals(brand, car.brand) &&
               Objects.equals(model, car.model) &&
               Objects.equals(type, car.type);
    }

    @Override
    public int hashCode() {
        return Objects.hash(brand, model, type);
    }

    @Override
    public String toString() {
        return String.format("Car{brand='%s', model='%s', type='%s', releaseDate=%s, basePrice=%s %s}",
                brand, model, type, releaseDate, basePrice, baseCurrency);
    }
} 