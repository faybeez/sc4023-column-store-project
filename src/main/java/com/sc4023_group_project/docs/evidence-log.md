
# Evidence Log

## Project
SC4023 Column Store Project

## Dataset
- File: `data/ResalePricesSingapore.csv`
- Total records loaded: `259237`

## Query Configuration Example
- Matric number: `A5656567B`
- Target year: `2017`
- Start month: `6`
- Allowed towns:
  - Jurong West
  - Pasir Ris
  - Tampines

## Baseline Approach
Description:
- For every `(x, y)` pair:
  - scan the full dataset
  - filter by time window
  - filter by allowed towns
  - filter by floor area threshold
  - compute minimum price per square meter

Observed result:
- Valid `(x, y)` pairs: `568`
- Scan time: `63.427 ms`
- CSV write time: `18.764 ms`
- Output file: `ScanResult_A5656567B_baseline.csv`

## Optimized Approach
Description:
- For each `x`:
  - scan the dataset once
  - for each qualifying row, update all eligible `y` values in one pass
- This reduces repeated scanning across many `(x, y)` pairs

Observed result:
- Valid `(x, y)` pairs: `568`
- Scan time: `12.898 ms`
- CSV write time: `24.859 ms`
- Output file: `ScanResult_A5656567B_optimized.csv`

## Comparison
- Baseline valid pair count: `568`
- Optimized valid pair count: `568`
- Functional correctness preserved: `Yes`
- Approximate speedup: `4.9x`

## Validation Example
Query:
- `x = 3`
- `y = 85`

Validation output:
- Matched row index: `45891`
- Year: `2017`
- Month: `6`
- Town: `JURONG WEST`
- Block: `810`
- Floor Area: `107.0`
- Flat Model: `Model A`
- Lease Commence Date: `1993`
- Resale Price: `307000`
- Price Per Sqm: `2869.158878504673`
- Threshold Pass: `true`

## Screenshots to Capture
- Baseline run terminal output
- Optimized run terminal output
- Validation run terminal output
- Generated baseline CSV
- Generated optimized CSV
- Manual Excel/Sheets validation screenshot

## Notes
- Both baseline and optimized implementations are kept runnable for comparison.
- Temporary validation/debug blocks may remain commented during development.
- Final submission should clean up unnecessary debug prints.