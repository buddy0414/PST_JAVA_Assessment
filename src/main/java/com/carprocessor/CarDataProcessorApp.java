package com.carprocessor;

import com.carprocessor.cli.CliConfig;
import com.carprocessor.cli.CommandLineInterface;
import com.carprocessor.filter.CarFilter;
import com.carprocessor.model.Brand;
import com.carprocessor.model.Car;
import com.carprocessor.output.JsonOutputFormatter;
import com.carprocessor.output.OutputFormatter;
import com.carprocessor.output.TableOutputFormatter;
import com.carprocessor.output.XmlOutputFormatter;
import com.carprocessor.parser.CSVBrandParser;
import com.carprocessor.parser.DataMerger;
import com.carprocessor.parser.XMLCarParser;
import com.carprocessor.sort.CarSorter;
import org.apache.commons.cli.ParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Main application class for the Car Data Processor
 */
public class CarDataProcessorApp {
    private static final Logger logger = LoggerFactory.getLogger(CarDataProcessorApp.class);
    
    private final CommandLineInterface cli;
    private final CSVBrandParser csvParser;
    private final XMLCarParser xmlParser;
    private final DataMerger dataMerger;
    private final CarFilter carFilter;
    private final CarSorter carSorter;

    public CarDataProcessorApp() {
        this.cli = new CommandLineInterface();
        this.csvParser = new CSVBrandParser();
        this.xmlParser = new XMLCarParser();
        this.dataMerger = new DataMerger();
        this.carFilter = new CarFilter();
        this.carSorter = new CarSorter();
    }

    public static void main(String[] args) {
        CarDataProcessorApp app = new CarDataProcessorApp();
        
        try {
            app.run(args);
        } catch (Exception e) {
            logger.error("Application failed", e);
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Main application entry point
     * 
     * @param args command line arguments
     * @throws Exception if processing fails
     */
    public void run(String[] args) throws Exception {
        // Parse command line arguments
        CliConfig config;
        try {
            config = cli.parseArguments(args);
        } catch (ParseException e) {
            System.err.println("Error parsing arguments: " + e.getMessage());
            cli.printHelp();
            return;
        }

        // Show help if requested
        if (config.isShowHelp()) {
            cli.printHelp();
            return;
        }

        logger.info("Starting Car Data Processor with config: {}", config);

        // Load and process data
        List<Car> cars = loadAndMergeData(config);
        
        if (cars.isEmpty()) {
            System.out.println("No car data found.");
            return;
        }

        logger.info("Loaded {} cars", cars.size());

        // Apply filters
        if (config.hasFilters()) {
            cars = carFilter.filterByCriteria(cars, config.getFilterCriteria());
            logger.info("After filtering: {} cars", cars.size());
        }

        // Apply sorting
        cars = carSorter.sortByCriteria(cars, config.getSortCriteria());
        logger.info("Applied sorting: {}", config.getSortCriteria());

        // Format and output results
        String output = formatOutput(cars, config.getOutputFormat());
        writeOutput(output, config.getOutputFile());

        logger.info("Processing completed successfully");
    }

    /**
     * Load data from input files and merge them
     * 
     * @param config CLI configuration
     * @return merged list of cars
     * @throws IOException if file reading fails
     */
    private List<Car> loadAndMergeData(CliConfig config) throws IOException {
        List<Car> cars = new ArrayList<>();
        List<Brand> brands = new ArrayList<>();

        // Load CSV data if provided
        if (config.getCsvFile() != null) {
            try {
                brands = csvParser.parseBrands(config.getCsvFile());
                logger.info("Loaded {} brands from CSV", brands.size());
            } catch (Exception e) {
                logger.error("Failed to parse CSV file: {}", config.getCsvFile(), e);
                throw new IOException("Failed to parse CSV file: " + config.getCsvFile(), e);
            }
        }

        // Load XML data if provided
        if (config.getXmlFile() != null) {
            try {
                cars = xmlParser.parseCars(config.getXmlFile());
                logger.info("Loaded {} cars from XML", cars.size());
            } catch (Exception e) {
                logger.error("Failed to parse XML file: {}", config.getXmlFile(), e);
                throw new IOException("Failed to parse XML file: " + config.getXmlFile(), e);
            }
        }

        // Merge data based on what's available
        if (!cars.isEmpty() && !brands.isEmpty()) {
            // Both XML and CSV data available - merge them
            return dataMerger.mergeData(cars, brands);
        } else if (!cars.isEmpty()) {
            // Only XML data available - add brand info from model mapping
            return dataMerger.addBrandInfoToCars(cars);
        } else if (!brands.isEmpty()) {
            // Only CSV data available - create cars from brands
            return dataMerger.createCarsFromBrands(brands);
        } else {
            // No data found
            return new ArrayList<>();
        }
    }

    /**
     * Format output according to specified format
     * 
     * @param cars list of cars to format
     * @param format output format
     * @return formatted output string
     */
    private String formatOutput(List<Car> cars, String format) {
        OutputFormatter formatter = getOutputFormatter(format);
        return formatter.format(cars);
    }

    /**
     * Get appropriate output formatter for the specified format
     * 
     * @param format output format name
     * @return output formatter instance
     */
    private OutputFormatter getOutputFormatter(String format) {
        switch (format.toLowerCase()) {
            case "json":
                return new JsonOutputFormatter();
            case "xml":
                return new XmlOutputFormatter();
            case "table":
            default:
                return new TableOutputFormatter();
        }
    }

    /**
     * Write output to file or stdout
     * 
     * @param output formatted output string
     * @param outputFile output file path (null for stdout)
     * @throws IOException if writing fails
     */
    private void writeOutput(String output, String outputFile) throws IOException {
        if (outputFile != null) {
            try (FileWriter writer = new FileWriter(outputFile)) {
                writer.write(output);
                System.out.println("Output written to: " + outputFile);
            }
        } else {
            System.out.println(output);
        }
    }
} 