package com.carprocessor.filter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Encapsulates filter criteria for car filtering
 */
public class FilterCriteria {
    private String brand;
    private String type;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private String currency;
    private LocalDate fromDate;
    private LocalDate toDate;

    public FilterCriteria() {
    }

    public FilterCriteria(String brand, String type, BigDecimal minPrice, BigDecimal maxPrice, 
                         String currency, LocalDate fromDate, LocalDate toDate) {
        this.brand = brand;
        this.type = type;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.currency = currency;
        this.fromDate = fromDate;
        this.toDate = toDate;
    }

    // Getters and Setters
    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public BigDecimal getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public void setFromDate(LocalDate fromDate) {
        this.fromDate = fromDate;
    }

    public LocalDate getToDate() {
        return toDate;
    }

    public void setToDate(LocalDate toDate) {
        this.toDate = toDate;
    }

    public boolean hasFilters() {
        return brand != null || type != null || minPrice != null || maxPrice != null || 
               fromDate != null || toDate != null;
    }

    @Override
    public String toString() {
        return String.format("FilterCriteria{brand='%s', type='%s', priceRange=[%s,%s] %s, dateRange=[%s,%s]}",
                brand, type, minPrice, maxPrice, currency, fromDate, toDate);
    }
} 