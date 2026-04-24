# SC4023 Column Store Project - Group 27

- Law Zhi Xuan
- Faybeata
- Yi Xiang

## Overview
This project implements a **column-oriented data management program** for the SC4023 semester group project.

The application reads the `ResalesPricesSingapore.csv`, stores it in column store format, parses a matric number into query constraints, scans all required (x, y) query pairs, and writes valid results to CSV.

Current pipeline:
1. Choose storage implementation:
   - ColumnStore (baseline column layout)
   - ImprovedColumnStore (encoded and sorted layout)
2. Load a previously saved store or build from CSV
3. Parse matric number into:
   - target year
   - start month
   - allowed towns
4. Scan all (x, y) pairs where:
   - x = 1..8
   - y = 80..150
5. Find the minimum **price per square meter** for each query
6. Keep only results that pass threshold filtering
7. Write output to `ScanResult_<MatricNum>.csv`

---

## Project Structure

```text
sc4023-column-store-project/
├── data/
│   ├── ResalePricesSingapore.csv
│   └── saved_stores/
│       ├── columnstore/
│       └── improvedcolumnstore/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── sc4023_group_project/
│   │               ├── App.java
│   │               ├── output/
│   │               │   └── ResultCsvWriter.java
│   │               ├── query/
│   │               │   ├── MatricQueryParser.java
│   │               │   ├── QueryConfig.java
│   │               │   ├── ScanEngine.java
│   │               │   └── ScanResult.java
│   │               ├── storage/
│   │               │   ├── ColumnStore.java
│   │               │   ├── IColumnStore.java
│   │               │   └── ImprovedColumnStore.java
│   │               └── docs/
│   │                   ├── evidence-log.md
│   │                   └── report-outline.md
│   └── test/
│       ├── java/
│       │   └── com/
│       │       └── sc4023_group_project/
│       │           └── AppTest.java
│       └── resources/
│           └── expected/
├── pom.xml
├── README.md
```

---

## File-by-File Explanation

### `data/ResalePricesSingapore.csv`
Main dataset used by the project.  
Contains HDB resale flat transactions from 2015 to 2025.

### `src/main/java/com/sc4023_group_project/App.java`
Main entry point with an interactive command line interface (CLI).

Responsibilities:
- load the dataset
- present interactive menu for:
  - selecting storage type (ColumnStore vs ImprovedColumnStore)
  - loading from a previous column store
  - saving the store into a .store format
  - selecting algorithm (baseline vs optimized)
- parse the matric number from user input or command-line
- run the selected scan and measure performance
- write the output CSV file

**Key methods**:
- `askStoreType()` - prompts user to choose ColumnStore or ImprovedColumnStore
- `runFlow()` - displays algorithm menu and routes to appropriate method
- `askAndLoadStore()` - loads the store from a previously saved file
- `askAndSaveStore()` - saves the column store into a .store format
- `runBaseline()`, `runOptimized()` - Scanning algorithms

### `src/main/java/com/sc4023_group_project/storage/IColumnStore.java`
Interface used to create ColumnStore and ImprovedColumnStore for easier abstraction.

### `src/main/java/com/sc4023_group_project/storage/ColumnStore.java`
Baseline column store.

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
Optimized column store.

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
Holds all parsed query settings.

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

Baseline path:
- `scanSingleQuery()` computes one (x, y) result
- `scanAllValidQueriesBaseline()` loops all x/y pairs

Optimized path:
- `scanAllValidQueriesOptimized()` batches all y for each x in one pass
- ImprovedColumnStore path uses binary search bounds on sorted yearMonthCode

### `src/main/java/com/sc4023_group_project/query/ScanResult.java`
Represents one query result with:
- x, y
- found/not-found status
- matching row index
- minimum price per square meter

### `src/main/java/com/sc4023_group_project/output/ResultCsvWriter.java`
Writes result rows to CSV with decoded values based on store type.

### `src/test/java/com/sc4023_group_project/AppTest.java`
Contains integration-style test flows for:
- normal store + baseline
- normal store + optimized
- improved store + baseline
- improved store + optimized

Maven configuration file.

Used for:
- project metadata
- Java version configuration
- dependency management
- Maven exec plugin configuration

### `Semester_Group_Project.pdf`
The original assignment brief.

---

## How the Program Works

### 1. Select Store Type
At startup, you choose:
1. Normal Column Store
2. Improved Column Store

### 2. Load or Build Store
The program asks whether to load a previously saved store.
- If yes: enter store date (for example 20260424), then load from `data/saved_stores/...`
- If no: build the selected store from `data/ResalePricesSingapore.csv`

After building, you can choose to save the store as `.store` files for faster future startup.

### 3. Parse Matric Number
The matric number is converted into query constraints:
- target year
- start month
- allowed towns

Example:
- Matric: `A5656567B`
- Target year: `2017`
- Start month: `6`
- Allowed towns: Jurong West, Pasir Ris, Tampines

### 4. Run Scan Mode
From the run menu, choose:
1. baseline
2. optimized

The engine scans all:
- x = 1..8
- y = 80..150

For each pair, it:
- filters by time window based on x
- filters by allowed towns
- filters by floor area >= y
- computes resalePrice / floorAreaSqm
- keeps the minimum value

### 5. Write Output CSV
Output file is named:
- `ScanResult_<MatricNumber>.csv`

Each output row contains:
- x, y
- Year, Month
- Town, Block
- Floor_Area
- Flat_Model
- Lease_Commence_Date
- Price_Per_Square_Meter

---

## Requirements

Install:
- Java 17
- Maven
- Git

Check versions:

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

### Run (interactive)

```powershell
mvn exec:java
```

### Test

```powershell
mvn test
```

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

## Performance Notes

### Baseline vs Optimized
- Baseline computes one query pair at a time.
- Optimized batches all y values per x, reducing repeated scans.

### Why ImprovedColumnStore Helps
- Encodes repeated strings to integers to reduce memory overhead.
- Sorts by yearMonthCode so date-window filtering can use binary search bounds.
- Keeps reverse mappings so output remains human-readable.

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

## Development Notes

- For development purposes, the filenames for baseline and optimized were distinctive (_baseline & _optimized respectively)
- Prefer cleaning old commented code and relying on Git history.
- Validate generated CSV outputs against expected sample files in tests.

---
