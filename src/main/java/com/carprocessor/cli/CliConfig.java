package com.carprocessor.cli;

import com.carprocessor.filter.FilterCriteria;
import com.carprocessor.sort.SortCriteria;

/**
 * Configuration object holding parsed command line arguments
 */
public class CliConfig {
    private String csvFile;
    private String xmlFile;
    private String outputFormat = "table";
    private String outputFile;
    private FilterCriteria filterCriteria;
    private SortCriteria sortCriteria;
    private boolean showHelp;

    public CliConfig() {
        this.filterCriteria = new FilterCriteria();
        this.sortCriteria = new SortCriteria();
    }

    // Getters and Setters
    public String getCsvFile() {
        return csvFile;
    }

    public void setCsvFile(String csvFile) {
        this.csvFile = csvFile;
    }

    public String getXmlFile() {
        return xmlFile;
    }

    public void setXmlFile(String xmlFile) {
        this.xmlFile = xmlFile;
    }

    public String getOutputFormat() {
        return outputFormat;
    }

    public void setOutputFormat(String outputFormat) {
        this.outputFormat = outputFormat;
    }

    public String getOutputFile() {
        return outputFile;
    }

    public void setOutputFile(String outputFile) {
        this.outputFile = outputFile;
    }

    public FilterCriteria getFilterCriteria() {
        return filterCriteria;
    }

    public void setFilterCriteria(FilterCriteria filterCriteria) {
        this.filterCriteria = filterCriteria;
    }

    public SortCriteria getSortCriteria() {
        return sortCriteria;
    }

    public void setSortCriteria(SortCriteria sortCriteria) {
        this.sortCriteria = sortCriteria;
    }

    public boolean isShowHelp() {
        return showHelp;
    }

    public void setShowHelp(boolean showHelp) {
        this.showHelp = showHelp;
    }

    public boolean hasInputFiles() {
        return csvFile != null || xmlFile != null;
    }

    public boolean hasFilters() {
        return filterCriteria != null && filterCriteria.hasFilters();
    }

    @Override
    public String toString() {
        return String.format("CliConfig{csvFile='%s', xmlFile='%s', outputFormat='%s', " +
                           "outputFile='%s', filterCriteria=%s, sortCriteria=%s, showHelp=%s}",
                csvFile, xmlFile, outputFormat, outputFile, filterCriteria, sortCriteria, showHelp);
    }
} 