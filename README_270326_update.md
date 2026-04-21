# SC4023 Column Store Project

## Overview
This project implements a **column-oriented data management program** for the SC4023 semester group project.

The program reads the `ResalePricesSingapore.csv` dataset, stores the data in **column form**, parses a chosen **matric number** into query conditions, scans the dataset for all required `(x, y)` query pairs, and writes the valid results to an output CSV file.

Current baseline pipeline:
1. Load HDB resale transaction data into a column store
2. Parse matric number into:
   - target year
   - starting month
   - allowed towns
3. Scan all `(x, y)` pairs where:
   - `x = 1..8`
   - `y = 80..150`
4. Find the minimum **price per square meter** for each query
5. Keep only results that satisfy the threshold
6. Write the output to `ScanResult_<MatricNum>.csv`

---

## Project Structure

```text
sc4023-column-store-project/
├── data/
│   └── ResalePricesSingapore.csv
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── sc4023_group_project/
│   │               ├── App.java
│   │               ├── storage/
│   │               │   ├── ColumnStore.java
│   │               │   ├── IColumnStore.java
│   │               │   └── ImprovedColumnStore.java
│   │               ├── query/
│   │               │   ├── MatricQueryParser.java
│   │               │   ├── QueryConfig.java
│   │               │   ├── ScanEngine.java
│   │               │   └── ScanResult.java
│   │               └── output/
│   │                   └── ResultCsvWriter.java
│   └── test/
│       └── java/
│           └── com/
│               └── sc4023_group_project/
│                   └── AppTest.java
├── target/
├── .gitignore
├── pom.xml
├── README.md
└── Semester_Group_Project.pdf
```

---

## File-by-File Explanation

### `data/ResalePricesSingapore.csv`
Main dataset used by the project.  
Contains HDB resale flat transactions from 2015 to 2025.

### `src/main/java/com/sc4023_group_project/App.java`
Main entry point of the program with interactive menu system.

Responsibilities:
- load the dataset
- present interactive menu for:
  - selecting storage type (ColumnStore vs ImprovedColumnStore)
  - selecting algorithm (baseline vs optimized)
- parse the matric number from user input or command-line
- run the selected scan and measure performance
- write the output CSV file

**Key methods**:
- `askStoreType()` - prompts user to choose ColumnStore or ImprovedColumnStore
- `runFlow()` - displays algorithm menu and routes to appropriate method
- `runBaseline()`, `runOptimized()` - Scanning algorithms

### `src/main/java/com/sc4023_group_project/storage/IColumnStore.java`
Interface used to create ColumnStore and ImprovedColumnStore for easier abstraction.

### `src/main/java/com/sc4023_group_project/storage/ColumnStore.java`
Implements the **column-oriented storage layer**.

Responsibilities:
- read the CSV file
- store each attribute in a separate array
- maintain row alignment across all arrays
- provide compact representations such as:
  - `year`
  - `month`
  - `yearMonthCode`
  - `townCode`

Stored columns include:
- `month`
- `year`
- `yearMonthCode`
- `townCode`
- `town`
- `flatType`
- `block`
- `streetName`
- `storeyRange`
- `floorAreaSqm`
- `flatModel`
- `leaseCommenceDate`
- `resalePrice`

### `src/main/java/com/sc4023_group_project/storage/ImprovedColumnStore.java`
Optimized column-oriented storage with encoding and sorting.

Key features:
- **Dictionary encoding**: Repeated values (town, flatType, storeyRange, block, streetName) mapped to integers
- **Sorted by yearMonthCode**: Enables binary search optimization for time-window queries
- **Composite fields**: `yearMonthCode = year * 12 + month` for efficient range filtering
- **Reverse mappings**: Maps to decode integers back to original values for output

Stored columns:
- Encoded: `townCode[]` (0-9), `flatTypeCode[]`, `flatModelCode[]`, `blockCode[]`, `streetNameCode[]`
- Parsed: `storeyRangeMin[]`, `storeyRangeMax[]`
- Composite: `yearMonthCode[]` (sorted)
- Auxiliary: `startIndex[]` (stores group boundaries for fast access)

### `src/main/java/com/sc4023_group_project/query/MatricQueryParser.java`
Parses the matric number into the query conditions required by the project brief.

Responsibilities:
- extract digits from the matric number
- derive the starting month
- derive the target year
- derive the list of allowed towns

### `src/main/java/com/sc4023_group_project/query/QueryConfig.java`
Stores the parsed query configuration.

Contains:
- matric number
- target year
- start month
- start year-month code
- allowed town codes
- allowed town names
- allowed town mask for fast lookup

### `src/main/java/com/sc4023_group_project/query/ScanEngine.java`
Implements the scanning logic with multiple implementations.

**Baseline algorithms**:
- `scanSingleQuery()` - full scan on ColumnStore for single (x, y) pair & full scan on ImprovedColumnStore (uses binary search bounds)

**Optimized algorithms**:
- `scanAllValidQueriesOptimized()` - 8 passes on ColumnStore with batch aggregation & 8 passes on ImprovedColumnStore with binary search bounds

### `src/main/java/com/sc4023_group_project/query/ScanResult.java`
Represents the result of a single query pair.

Contains:
- `x`
- `y`
- whether a result was found
- row index of the matched record
- minimum price per square meter

### `src/main/java/com/sc4023_group_project/output/ResultCsvWriter.java`
Handles writing the final output CSV file.

Responsibilities:
- format and write valid results
- generate the final output file:
  - `ScanResult_<MatricNum>.csv`

### `src/test/java/com/sc4023_group_project/AppTest.java`
Basic test file created by the Maven template.  
Can be expanded later if more formal testing is added.

### `pom.xml`
Maven configuration file.

Used for:
- project metadata
- Java version configuration
- dependency management
- Maven exec plugin configuration

### `Semester_Group_Project.pdf`
The original assignment brief.

### `target/`
Generated build output from Maven.  
This folder is auto-generated and should not be manually edited.

---

## How the Program Works

### 1. Load Data
The CSV is loaded into a ColumnStore (or ImprovedColumnStore for optimization), where each attribute is stored in its own array.

### 2. Parse Matric Number
The matric number determines:
- target year
- starting month
- valid towns

Example:
- Matric: `A5656567B`
- Target year: `2017`
- Start month: `6`
- Allowed towns: Jurong West, Pasir Ris, Tampines

### 3. Scan Queries
The program scans all:
- `x = 1..8`
- `y = 80..150`

For each pair, it:
- checks whether the record is within the time window
- checks whether the town is allowed
- checks whether `floorArea >= y`
- computes `resalePrice / floorArea`
- keeps the minimum value

### 4. Write Output
All valid results are written to:
```text
ScanResult_<MatricNum>.csv
```

---

## Requirements

Make sure the following are installed:

- **Java 17**
- **Maven**
- **Git**
- **VS Code** or another Java IDE

To check:
```powershell
java -version
javac -version
mvn -version
git --version
```

---

## Build and Run

### Compile
```powershell
mvn clean compile
```

### Run (interactive menu)
```powershell
mvn exec:java
```

The program will prompt:
1. Choose either ColumnStore or ImprovedColumnStore
2. Choose baseline or optimized
3. Confirm matric number or enter a new one
4. View performance results
5. Repeat or exit

### Test
```powershell
mvn test
```

The program will automatically test for all 4 combinations:
1. Column Store with baseline query
2. Column Store with optimized query
3. Improved Column Store with baseline query
4. Improved Column Store with optimized query

---

## Example Output
The program generates a CSV file such as:

```text
ScanResult_A5656567B.csv
```

Example columns:
- `x`
- `y`
- `Year`
- `Month`
- `Town`
- `Block`
- `Floor_Area`
- `Flat_Model`
- `Lease_Commence_Date`
- `Price_Per_Square_Meter`

---

## Performance Improvements

### Execution Time Reduction
| Metric | Baseline | Optimized | Improvement |
|--------|----------|-----------|----------|
| Queries per pass | 1 | 71 (all y-values) | 71× |
| Records scanned per query window | 259,000 | 2-5,000 | 50-100× |
| Total comparisons | ~131M | ~2M | 65× |

### Memory Usage Reduction (ImprovedColumnStore)
- Dictionary encoding: ~60-87% savings on string columns
- Composite `yearMonthCode`: Frees separate year/month columns
- **Estimated total**: 30-40% smaller memory footprint

### How to Compare Performance
Run the program with both ColumnStore and ImprovedColumnStore, then compare:
1. **Baseline timing**: Shows how much batch aggregation helps
2. **Optimized timing**: Shows additional binary search benefit
3. **Output validation**: Ensure both produce identical results

To benchmark programmatically, the performance report includes:
- Data load time
- Query scan time (by algorithm)
- Output write time

---

## Current Implementation Status

### Completed
- ✅ column-store CSV loading
- ✅ matric number parsing
- ✅ single-query scan (baseline)
- ✅ full (x, y) query scan (baseline)
- ✅ optimized algorithm with batch aggregation
- ✅ ImprovedColumnStore with dictionary encoding (town, flatType, flatModel)
- ✅ Data sorting by yearMonthCode
- ✅ Binary search optimization (lowerBound/upperBound)
- ✅ Optimized scanning on ImprovedColumnStore
- ✅ Interactive menu system
- ✅ CSV output generation
- ✅ **NEW**: Block and street name encoding (85-95% memory savings per field)

### Optional Enhancements (Not Required)
- ⭕ Comprehensive benchmark report with timing comparisons
- ⭕ Matric format validation (regex)

---

## Notes for Development

- Temporary testing code in `App.java` may be kept commented during development.
- Before final submission, remove unnecessary debug output and overly old commented blocks.
- Use Git history for version tracking instead of keeping too many old implementations inside the final codebase.

---

## Suggested Next Steps
1. Validate several output rows manually against the source CSV
2. Compare calculations in Excel or Google Sheets
3. Improve scan efficiency
4. Finalize report screenshots and explanation
5. Clean up code for submission

---

## Authors
SC4023 project group
