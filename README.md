# Car Data Processor

A professional Java CLI application for parsing and processing automotive data from XML and CSV files with advanced filtering, sorting, and output capabilities.

## Features

- **Multi-Format Input**: XML car specifications and CSV brand data
- **Advanced Filtering**: Filter by brand, type, price range, and release dates
- **Flexible Sorting**: Sort by release year, price, brand, type, or currency-specific pricing
- **Multiple Output Formats**: Console table, JSON, and XML output
- **File Operations**: Save results to files or display in console
- **Multi-Currency Support**: Handle pricing in USD, EUR, GBP, and JPY

## Quick Start

### Prerequisites
- Java 11 or higher

### Running the Application

```bash
# Display help
java -jar target/car-data-processor-1.0.0.jar --help

# Basic usage with sample data
java -jar target/car-data-processor-1.0.0.jar --xml carsType.xml

# Advanced filtering and JSON output
java -jar target/car-data-processor-1.0.0.jar --xml carsType.xml --filter-brand Toyota --format json
```

## Usage Examples

### Basic Operations
```bash
# Show all cars in table format
java -jar target/car-data-processor-1.0.0.jar --xml carsType.xml

# Combine XML and CSV data
java -jar target/car-data-processor-1.0.0.jar --xml carsType.xml --csv CarsBrand.csv
```

### Filtering
```bash
# Filter by brand
java -jar target/car-data-processor-1.0.0.jar --xml carsType.xml --filter-brand Toyota

# Filter by type and price range
java -jar target/car-data-processor-1.0.0.jar --xml carsType.xml --filter-type SUV --filter-min-price 30000

# Filter by date range
java -jar target/car-data-processor-1.0.0.jar --csv CarsBrand.csv --filter-from-date 2023-01-01
```

### Sorting
```bash
# Sort by price (highest to lowest)
java -jar target/car-data-processor-1.0.0.jar --xml carsType.xml --sort price

# Currency-based sorting (SUVs in EUR, Sedans in JPY, Trucks in USD)
java -jar target/car-data-processor-1.0.0.jar --xml carsType.xml --sort type-currency
```

### Output Formats
```bash
# JSON output
java -jar target/car-data-processor-1.0.0.jar --xml carsType.xml --format json

# Save to file
java -jar target/car-data-processor-1.0.0.jar --xml carsType.xml --format json --output results.json

# XML output
java -jar target/car-data-processor-1.0.0.jar --xml carsType.xml --format xml
```

## Command Line Options

### Input Options
- `-x, --xml <FILE>` - XML file containing car data
- `-c, --csv <FILE>` - CSV file containing brand data

### Filter Options
- `--filter-brand <BRAND>` - Filter by brand name
- `--filter-type <TYPE>` - Filter by car type (SUV, Sedan, Truck)
- `--filter-min-price <PRICE>` - Filter by minimum price
- `--filter-max-price <PRICE>` - Filter by maximum price
- `--filter-currency <CURRENCY>` - Currency for price filtering
- `--filter-from-date <DATE>` - Filter by release date from (yyyy-MM-dd)
- `--filter-to-date <DATE>` - Filter by release date to (yyyy-MM-dd)

### Sort Options
- `-s, --sort <FIELD>` - Sort field: release-year, price, type-currency, brand, type
- `--sort-currency <CURRENCY>` - Currency for price sorting
- `--sort-ascending` - Sort in ascending order (default: descending)

### Output Options
- `-f, --format <FORMAT>` - Output format: table, xml, json (default: table)
- `-o, --output <FILE>` - Output file (default: stdout)
- `-h, --help` - Show help message

## Sample Data

The application includes sample data files:
- `carsType.xml` - Car specifications with multi-currency pricing
- `CarsBrand.csv` - Brand information with release dates

## Building from Source

If you need to build the application from source:

```bash
# Requires Maven 3.6+ and Java 11+
mvn clean package

# The executable JAR will be created in target/
```

## Input File Formats

### XML Format (Car Data)
```xml
<cars>
    <car>
        <type>SUV</type>
        <model>RAV4</model>
        <price currency="USD">25000.00</price>
        <prices>
            <price currency="EUR">23000.00</price>
            <price currency="JPY">2800000.00</price>
        </prices>
    </car>
</cars>
```

### CSV Format (Brand Data)
```csv
Brand,ReleaseDate
Toyota,01/15/2023
Honda,11/20/2022
```

## Output Examples

### Table Format
```
+--------------------------------------------------------------------------------+
| Brand           | Model        | Type     | Release Date | Price      | Currency     |
+--------------------------------------------------------------------------------+
| Tesla           | Model X      | SUV      | 2023-02-05   | 80000.00   | USD          |
| Toyota          | RAV4         | SUV      | 2023-01-15   | 25000.00   | USD          |
+--------------------------------------------------------------------------------+
Total cars: 2
```

### JSON Format
```json
{
  "cars": [
    {
      "brand": "Tesla",
      "model": "Model X",
      "type": "SUV",
      "basePrice": 80000.00,
      "baseCurrency": "USD",
      "prices": {
        "USD": 80000.00,
        "EUR": 75000.00,
        "JPY": 8800000.00
      }
    }
  ],
  "total": 1
}
```

## Technical Details

- **Language**: Java 11+
- **Build Tool**: Maven
- **Dependencies**: Jackson (JSON), JDOM2 (XML), OpenCSV, Commons CLI
- **Architecture**: Modular design with pluggable components
- **Packaging**: Self-contained executable JAR with all dependencies

## License

This project is provided as-is for educational and assessment purposes. 