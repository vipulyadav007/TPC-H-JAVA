@echo off
REM TPCH Query 5 Java Build and Run Script for Windows

echo Building TPCH Query 5 Java Project...

REM Create directories
if not exist build mkdir build
if not exist data mkdir data
if not exist results mkdir results

REM Compile Java files
echo Compiling Java source files...

javac -d build src\*.java

if %ERRORLEVEL% EQU 0 (
    echo Compilation successful!
    echo.
    echo Usage examples:
    echo 1. Demo mode ^(no TPCH data required^):
    echo    java -cp build Main
    echo.
    echo 2. Single-threaded execution:
    echo    java -cp build TPCHQuery5 --r_name ASIA --start_date 1994-01-01 --end_date 1995-01-01 --threads 1 --table_path ./data --result_path ./results
    echo.
    echo 3. Multi-threaded execution ^(4 threads^):
    echo    java -cp build TPCHQuery5 --r_name ASIA --start_date 1994-01-01 --end_date 1995-01-01 --threads 4 --table_path ./data --result_path ./results
    echo.
    echo Note: Place your TPCH .tbl files in the './data' directory before running queries
    echo Required files: customer.tbl, orders.tbl, lineitem.tbl, supplier.tbl, nation.tbl, region.tbl
) else (
    echo Compilation failed!
    exit /b 1
)
