# Warehouse Management – Task 4: Test and Document Application

## Objective
Test and document the simulated warehouse management application from Task 3. Task 4 requires application testing, documented assumptions and decisions, supplied/licensed inputs only, and demonstrated results.

## Application under test
Java + MySQL JDBC application. It imports the supplied warehouse movement CSV and supports listing, adding, updating quantity, and deleting movement records. Input fields: `movement_id`, `sku`, `direction`, `quantity`, `warehouse`.

## Tests actually executed
Java model classes and CSV importer were compiled with `javac`. A temporary harness tested the supplied CSV and negative cases:
- TC01: supplied input parsed successfully; 24 rows (PASS).
- TC02: header-only/empty data input rejected (PASS).
- TC03: zero quantity rejected (PASS).
- TC04: duplicate movement ID rejected (PASS).
- TC05: missing input file rejected (PASS).
- TC06: model constructor rejected zero-quantity movement (PASS).

See `evidence/task4-java-validation-output.txt` and `evidence/task4-validation-evidence.csv`.

## Tests not run
Live MySQL persistence, transaction rollback, and database connection failure were NOT RUN because Maven and MySQL were unavailable in the execution environment. These are not marked PASS.

## Reproduce locally
1. Install JDK 17+, Maven, and MySQL Server 8.0+.
2. Execute `sql/schema.sql` in MySQL Workbench.
3. Set environment variables in PowerShell:
   ```powershell
   $env:DB_URL="jdbc:mysql://localhost:3306/warehouse_db?useSSL=false&serverTimezone=UTC"
   $env:DB_USER="root"
   $env:DB_PASSWORD="YOUR_LOCAL_MYSQL_PASSWORD"
   ```
4. From the project root:
   ```powershell
   mvn clean test
   mvn -q exec:java "-Dexec.args=import src/main/resources/practice-data.csv"
   mvn -q exec:java "-Dexec.args=list"
   ```
5. Verify: `USE warehouse_db; SELECT COUNT(*) FROM movements;`
   Expected after the first import into an empty database: 24.

## Assumptions and decisions
- Fictional practice case and supplied input only.
- Preserve input field names and values; do not silently fabricate missing values.
- Quantity is a positive whole number; direction is `in` or `out`.
- Movement IDs and SKUs are identifiers and are not edited.
- No opening stock or movement date is supplied; no verified on-hand balance or original event date is inferred.
- Database `created_at`, if present, is insertion time only.

## Limitations
- Database integration evidence must be captured locally with MySQL running.
- No GUI, authentication, stock valuation, or opening-stock reconciliation.
- CSV parser is scoped to the supplied simple comma-separated format.

## Evidence checklist
- [x] Java input/model validation executed and output saved.
- [ ] Maven/JUnit test suite run locally.
- [ ] MySQL import output captured.
- [ ] MySQL SELECT COUNT(*) result captured.
- [ ] Database transaction rollback test captured.
