# TPCH Query 5 Java Multithreading Project

## Overview
This is a Java implementation of TPCH Query 5 with multithreading support, converted from the original C++ specification. The project implements the following SQL query:

```sql
select 
    n_name, 
    sum(l_extendedprice * (1 - l_discount)) as revenue 
from 
    customer, 
    orders, 
    lineitem, 
    supplier, 
    nation, 
    region 
where 
    c_custkey = o_custkey 
    and l_orderkey = o_orderkey 
    and l_suppkey = s_suppkey 
    and c_nationkey = s_nationkey 
    and s_nationkey = n_nationkey 
    and n_regionkey = r_regionkey 
    and r_name = 'ASIA' 
    and o_orderdate >= '1994-01-01' 
    and o_orderdate < '1995-01-01' 
group by 
    n_name 
order by 
    revenue desc
```

## Project Structure
```
src/
├── Main.java           # Entry point and demo
├── TPCHQuery5.java     # Main query implementation with multithreading
├── Customer.java       # Customer table data model
├── Order.java          # Orders table data model
├── LineItem.java       # LineItem table data model
├── Supplier.java       # Supplier table data model
├── Nation.java         # Nation table data model
└── Region.java         # Region table data model
build.sh               # Linux/Mac build script
build.bat              # Windows build script
```

## Prerequisites
- Java 8 or higher (requires lambda expressions and streams)
- TPCH Data Generation Tool to generate test data at scale factor 2

## Data Preparation
1. Generate TPCH data using the TPC-H Data Generation Tool at scale factor 2
2. Place the generated `.tbl` files in the `data/` directory:
   - `customer.tbl`
   - `orders.tbl`
   - `lineitem.tbl`
   - `supplier.tbl`
   - `nation.tbl`
   - `region.tbl`

## Building the Project

### Windows
```cmd
build.bat
```

### Linux/Mac
```bash
chmod +x build.sh
./build.sh
```

### Manual Compilation
```bash
mkdir -p build data results
javac -d build src/*.java
```

## Running the Program

### Demo Mode (No Data Required)
```bash
java -cp build Main
```

### Single-Threaded Execution
```bash
java -cp build TPCHQuery5 --r_name ASIA --start_date 1994-01-01 --end_date 1995-01-01 --threads 1 --table_path ./data --result_path ./results
```

### Multi-Threaded Execution (4 threads)
```bash
java -cp build TPCHQuery5 --r_name ASIA --start_date 1994-01-01 --end_date 1995-01-01 --threads 4 --table_path ./data --result_path ./results
```

## Command Line Arguments
- `--r_name`: Region name to filter by (e.g., ASIA)
- `--start_date`: Start date for order date filter (YYYY-MM-DD format)
- `--end_date`: End date for order date filter (YYYY-MM-DD format)
- `--threads`: Number of threads to use (1 for single-threaded)
- `--table_path`: Path to directory containing TPCH .tbl files
- `--result_path`: Path to directory for output results

## Implementation Features

### Multithreading Strategy
1. **Parallel Data Loading**: All 6 tables are loaded concurrently using CompletableFuture
2. **Parallel Query Processing**: LineItem processing is divided into chunks and processed by multiple threads
3. **Thread-Safe Aggregation**: Uses ConcurrentHashMap and synchronized blocks for safe result aggregation

### Performance Optimizations
- Early filtering to reduce data processing
- Parallel streams for initial filtering operations
- Chunk-based processing to balance workload
- Efficient data structures (HashSet for lookups, HashMap for aggregation)

### Output
The program outputs:
1. Console display of results (nation name and revenue)
2. Execution time in milliseconds
3. Results file written to specified result path

## Expected Results Format
```
Nation               Revenue
-------------------------------------
INDONESIA        55502041.17
VIETNAM          55295086.96
CHINA            53724494.26
INDIA            52035512.75
JAPAN            45410175.70
```

## Performance Testing
To compare single-threaded vs multi-threaded performance:

1. Run with `--threads 1` and record execution time
2. Run with `--threads 4` and record execution time
3. Calculate speedup ratio

## Technical Details

### Data Models
- **Customer**: customerKey, nationKey
- **Order**: orderKey, customerKey, orderDate
- **LineItem**: orderKey, supplierKey, extendedPrice, discount
- **Supplier**: supplierKey, nationKey
- **Nation**: nationKey, name, regionKey
- **Region**: regionKey, name

### Join Strategy
The implementation uses in-memory hash joins:
1. Filter regions by name → get region keys
2. Filter nations by region keys → get nation keys
3. Filter suppliers and customers by nation keys
4. Filter orders by customer keys and date range
5. Process line items matching filtered orders and suppliers

### Memory Considerations
- All data is loaded into memory for maximum performance
- Consider JVM heap size for large datasets: `java -Xmx4g -cp build TPCHQuery5 ...`

## Troubleshooting
- **OutOfMemoryError**: Increase JVM heap size with `-Xmx` parameter
- **FileNotFoundException**: Ensure TPCH .tbl files are in the correct directory
- **DateTimeParseException**: Verify date format in orders.tbl is YYYY-MM-DD
- **NumberFormatException**: Check that numeric fields in .tbl files are properly formatted

## License
This project is for educational purposes as part of TPCH Query 5 implementation exercise.
