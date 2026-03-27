# Report Outline

## 1. Introduction
Briefly describe the goal of the project:
- build a column-oriented data management program
- process HDB resale flat data
- answer all required `(x, y)` query pairs
- output valid results in the required CSV format

## 2. Data Storage Design
Explain:
- why a column-store structure was used
- how each column is stored in a separate array
- how row alignment is preserved using array index positions
- why compact fields such as `yearMonthCode` and `townCode` were added

Possible points:
- reduced per-record object overhead
- simpler column-based scanning
- easier filtering on selected attributes

## 3. Query Configuration
Explain how the matric number is parsed to derive:
- target year
- start month
- allowed towns

Include the digit-to-town mapping logic.

## 4. Baseline Query Processing
Explain the first correct implementation:
- full dataset scan for every `(x, y)` pair
- filter by time window, town, and floor area
- compute minimum price per square meter
- keep only valid results below threshold

Mention:
- simple and correct
- but repetitive due to repeated full scans

## 5. Optimization
Explain the improvement:
- instead of scanning the full dataset separately for every `(x, y)`,
  the optimized version scans once per `x`
- each matching row updates all eligible `y` values at the same time

Why this helps:
- avoids repeated scanning work
- reuses row information across multiple floor area thresholds
- improves efficiency while preserving correctness

## 6. Experimental Results
Include:
- total records loaded
- baseline timing
- optimized timing
- speedup
- number of valid pairs in both versions

Current measured values:
- Baseline scan time: `63.427 ms`
- Optimized scan time: `12.898 ms`
- Speedup: about `4.9x`
- Valid pairs in both versions: `568`

## 7. Validation
Show at least one manually verified query result.

Suggested validation example:
- Matric number: `A5656567B`
- Query: `(x=3, y=85)`
- Result row:
  - Year: `2017`
  - Month: `6`
  - Town: `JURONG WEST`
  - Block: `810`
  - Floor Area: `107.0`
  - Flat Model: `Model A`
  - Lease Commence Date: `1993`
  - Resale Price: `307000`
  - Price per sqm: `2869.158878504673`

Then show:
- why the row satisfies filters
- how price per sqm is computed
- that it passes the threshold

## 8. Conclusion
Summarize:
- successful column-store implementation
- correct query processing
- measurable efficiency improvement
- validation of correctness