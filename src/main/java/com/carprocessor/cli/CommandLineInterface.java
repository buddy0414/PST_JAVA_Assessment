package com.carprocessor.cli;

import com.carprocessor.filter.FilterCriteria;
import com.carprocessor.sort.SortCriteria;
import org.apache.commons.cli.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Command Line Interface for the Car Data Processor
 */
public class CommandLineInterface {
    private static final Logger logger = LoggerFactory.getLogger(CommandLineInterface.class);
    
    private final Options options;
    
    public CommandLineInterface() {
        this.options = createOptions();
    }
    
    /**
     * Parse command line arguments and return configuration
     * 
     * @param args command line arguments
     * @return parsed configuration
     * @throws ParseException if arguments are invalid
     */
    public CliConfig parseArguments(String[] args) throws ParseException {
        CommandLineParser parser = new DefaultParser();
        CommandLine cmd = parser.parse(options, args);
        
        CliConfig config = new CliConfig();
        
        // Input files
        config.setCsvFile(cmd.getOptionValue("csv"));
        config.setXmlFile(cmd.getOptionValue("xml"));
        
        // Output format
        config.setOutputFormat(cmd.getOptionValue("format", "table"));
        
        // Filter criteria
        FilterCriteria filterCriteria = parseFilterCriteria(cmd);
        config.setFilterCriteria(filterCriteria);
        
        // Sort criteria
        SortCriteria sortCriteria = parseSortCriteria(cmd);
        config.setSortCriteria(sortCriteria);
        
        // Output file
        config.setOutputFile(cmd.getOptionValue("output"));
        
        // Help
        config.setShowHelp(cmd.hasOption("help"));
        
        // Validate configuration
        validateConfig(config);
        
        return config;
    }
    
    /**
     * Print help message
     */
    public void printHelp() {
        HelpFormatter formatter = new HelpFormatter();
        formatter.setWidth(100);
        formatter.printHelp("java -jar car-data-processor.jar", 
                           "Car Data Processor - Parse and process CAR XML and CSV files\n\n", 
                           options, 
                           "\nExamples:\n" +
                           "  java -jar car-data-processor.jar --xml cars.xml --csv brands.csv\n" +
                           "  java -jar car-data-processor.jar --xml cars.xml --filter-brand Toyota --sort price\n" +
                           "  java -jar car-data-processor.jar --csv brands.csv --format json --output output.json\n" +
                           "  java -jar car-data-processor.jar --xml cars.xml --filter-type SUV --sort type-currency\n\n");
    }
    
    private Options createOptions() {
        Options opts = new Options();
        
        // Input options
        opts.addOption(Option.builder("x")
                .longOpt("xml")
                .hasArg()
                .argName("FILE")
                .desc("XML file containing car data")
                .build());
        
        opts.addOption(Option.builder("c")
                .longOpt("csv")
                .hasArg()
                .argName("FILE")
                .desc("CSV file containing brand data")
                .build());
        
        // Output options
        opts.addOption(Option.builder("f")
                .longOpt("format")
                .hasArg()
                .argName("FORMAT")
                .desc("Output format: table, xml, json (default: table)")
                .build());
        
        opts.addOption(Option.builder("o")
                .longOpt("output")
                .hasArg()
                .argName("FILE")
                .desc("Output file (default: stdout)")
                .build());
        
        // Filter options
        opts.addOption(Option.builder()
                .longOpt("filter-brand")
                .hasArg()
                .argName("BRAND")
                .desc("Filter by brand name")
                .build());
        
        opts.addOption(Option.builder()
                .longOpt("filter-type")
                .hasArg()
                .argName("TYPE")
                .desc("Filter by car type (SUV, Sedan, Truck)")
                .build());
        
        opts.addOption(Option.builder()
                .longOpt("filter-min-price")
                .hasArg()
                .argName("PRICE")
                .desc("Filter by minimum price")
                .build());
        
        opts.addOption(Option.builder()
                .longOpt("filter-max-price")
                .hasArg()
                .argName("PRICE")
                .desc("Filter by maximum price")
                .build());
        
        opts.addOption(Option.builder()
                .longOpt("filter-currency")
                .hasArg()
                .argName("CURRENCY")
                .desc("Currency for price filtering (default: base currency)")
                .build());
        
        opts.addOption(Option.builder()
                .longOpt("filter-from-date")
                .hasArg()
                .argName("DATE")
                .desc("Filter by release date from (yyyy-MM-dd)")
                .build());
        
        opts.addOption(Option.builder()
                .longOpt("filter-to-date")
                .hasArg()
                .argName("DATE")
                .desc("Filter by release date to (yyyy-MM-dd)")
                .build());
        
        // Sort options
        opts.addOption(Option.builder("s")
                .longOpt("sort")
                .hasArg()
                .argName("FIELD")
                .desc("Sort by field: release-year, price, type-currency, brand, type (default: release-year)")
                .build());
        
        opts.addOption(Option.builder()
                .longOpt("sort-currency")
                .hasArg()
                .argName("CURRENCY")
                .desc("Currency for price sorting (default: base currency)")
                .build());
        
        opts.addOption(Option.builder()
                .longOpt("sort-ascending")
                .desc("Sort in ascending order (default: descending)")
                .build());
        
        // Help
        opts.addOption(Option.builder("h")
                .longOpt("help")
                .desc("Show this help message")
                .build());
        
        return opts;
    }
    
    private FilterCriteria parseFilterCriteria(CommandLine cmd) {
        FilterCriteria criteria = new FilterCriteria();
        
        criteria.setBrand(cmd.getOptionValue("filter-brand"));
        criteria.setType(cmd.getOptionValue("filter-type"));
        criteria.setCurrency(cmd.getOptionValue("filter-currency"));
        
        // Parse price filters
        String minPriceStr = cmd.getOptionValue("filter-min-price");
        if (minPriceStr != null) {
            try {
                criteria.setMinPrice(new BigDecimal(minPriceStr));
            } catch (NumberFormatException e) {
                logger.warn("Invalid minimum price format: {}", minPriceStr);
            }
        }
        
        String maxPriceStr = cmd.getOptionValue("filter-max-price");
        if (maxPriceStr != null) {
            try {
                criteria.setMaxPrice(new BigDecimal(maxPriceStr));
            } catch (NumberFormatException e) {
                logger.warn("Invalid maximum price format: {}", maxPriceStr);
            }
        }
        
        // Parse date filters
        String fromDateStr = cmd.getOptionValue("filter-from-date");
        if (fromDateStr != null) {
            criteria.setFromDate(parseDate(fromDateStr));
        }
        
        String toDateStr = cmd.getOptionValue("filter-to-date");
        if (toDateStr != null) {
            criteria.setToDate(parseDate(toDateStr));
        }
        
        return criteria;
    }
    
    private SortCriteria parseSortCriteria(CommandLine cmd) {
        SortCriteria criteria = new SortCriteria();
        
        String sortField = cmd.getOptionValue("sort", "release-year");
        SortCriteria.SortField field = SortCriteria.SortField.fromCode(sortField);
        if (field != null) {
            criteria.setPrimarySortField(field);
        } else {
            logger.warn("Unknown sort field: {}, using default", sortField);
        }
        
        criteria.setCurrency(cmd.getOptionValue("sort-currency"));
        criteria.setAscending(cmd.hasOption("sort-ascending"));
        
        return criteria;
    }
    
    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        
        try {
            return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        } catch (DateTimeParseException e) {
            logger.warn("Invalid date format: {} (expected: yyyy-MM-dd)", dateStr);
            return null;
        }
    }
    
    private void validateConfig(CliConfig config) throws ParseException {
        if (config.isShowHelp()) {
            return; // Skip validation for help
        }
        
        // At least one input file is required
        if (config.getCsvFile() == null && config.getXmlFile() == null) {
            throw new ParseException("At least one input file (--csv or --xml) is required");
        }
        
        // Validate output format
        String format = config.getOutputFormat().toLowerCase();
        if (!format.equals("table") && !format.equals("xml") && !format.equals("json")) {
            throw new ParseException("Invalid output format: " + format + 
                                   " (supported: table, xml, json)");
        }
    }
} 