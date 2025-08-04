import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;

public class TPCHQuery5 {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final String regionName;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final int numThreads;
    private final String dataPath;

    // Data containers
    private Map<Integer, Customer> customerMap = new HashMap<>();
    private Map<Integer, Order> orderMap = new HashMap<>();
    private List<LineItem> lineItems = new ArrayList<>();
    private Map<Integer, Supplier> supplierMap = new HashMap<>();
    private Map<Integer, Nation> nationMap = new HashMap<>();
    private Map<Integer, Region> regionMap = new HashMap<>();

    public TPCHQuery5(String regionName, String startDate, String endDate, int numThreads, String dataPath) {
        this.regionName = regionName;
        this.startDate = LocalDate.parse(startDate, DATE_FORMATTER);
        this.endDate = LocalDate.parse(endDate, DATE_FORMATTER);
        this.numThreads = numThreads;
        this.dataPath = dataPath;
    }

    public static void main(String[] args) {
        if (args.length < 10) {
            printUsage();
            return;
        }

        Map<String, String> params = parseArguments(args);

        TPCHQuery5 query = new TPCHQuery5(
            params.get("r_name"),
            params.get("start_date"),
            params.get("end_date"),
            Integer.parseInt(params.get("threads")),
            params.get("table_path")
        );

        query.execute();
    }

    private static void printUsage() {
        System.out.println("Usage: java TPCHQuery5 --r_name <region> --start_date <date> --end_date <date> --threads <num> --table_path <path>");
        System.out.println("Example: java TPCHQuery5 --r_name ASIA --start_date 1994-01-01 --end_date 1995-01-01 --threads 4 --table_path ./data");
    }

    private static Map<String, String> parseArguments(String[] args) {
        Map<String, String> params = new HashMap<>();
        for (int i = 0; i < args.length; i += 2) {
            if (i + 1 < args.length) {
                params.put(args[i].substring(2), args[i + 1]);
            }
        }
        return params;
    }

    public void execute() {
        long startTime = System.currentTimeMillis();

        System.out.println("=== TPC-H Query 5 Execution ===");
        System.out.println("Region: " + regionName);
        System.out.println("Date Range: " + startDate + " to " + endDate);
        System.out.println("Threads: " + numThreads);
        System.out.println();

        try {
            loadData();
            Map<String, Double> results = executeQuery();
            printResults(results);

            long endTime = System.currentTimeMillis();
            System.out.println("\nExecution time: " + (endTime - startTime) + " ms");

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadData() throws IOException {
        System.out.println("Loading data...");

        loadRegions();
        loadNations();
        loadSuppliers();
        loadCustomers();
        loadOrders();
        loadLineItems();

        System.out.println("Data loaded successfully:");
        System.out.println("  Regions: " + regionMap.size());
        System.out.println("  Nations: " + nationMap.size());
        System.out.println("  Suppliers: " + supplierMap.size());
        System.out.println("  Customers: " + customerMap.size());
        System.out.println("  Orders: " + orderMap.size());
        System.out.println("  LineItems: " + lineItems.size());
        System.out.println();
    }

    private Map<String, Double> executeQuery() {
        System.out.println("Executing query...");

        // Find target region
        Integer targetRegionKey = null;
        for (Region region : regionMap.values()) {
            if (regionName.equals(region.name)) {
                targetRegionKey = region.regionKey;
                break;
            }
        }

        if (targetRegionKey == null) {
            System.out.println("Region '" + regionName + "' not found!");
            return new HashMap<>();
        }

        // Get nations in the target region
        Set<Integer> targetNations = new HashSet<>();
        for (Nation nation : nationMap.values()) {
            if (nation.regionKey == targetRegionKey) {
                targetNations.add(nation.nationKey);
            }
        }

        // Get suppliers in target nations
        Set<Integer> targetSuppliers = new HashSet<>();
        for (Supplier supplier : supplierMap.values()) {
            if (targetNations.contains(supplier.nationKey)) {
                targetSuppliers.add(supplier.supplierKey);
            }
        }

        // Get customers in target nations
        Set<Integer> targetCustomers = new HashSet<>();
        for (Customer customer : customerMap.values()) {
            if (targetNations.contains(customer.nationKey)) {
                targetCustomers.add(customer.customerKey);
            }
        }

        // Get valid orders
        Set<Integer> validOrders = new HashSet<>();
        for (Order order : orderMap.values()) {
            if (targetCustomers.contains(order.customerKey) &&
                !order.orderDate.isBefore(startDate) &&
                order.orderDate.isBefore(endDate)) {
                validOrders.add(order.orderKey);
            }
        }

        // Process line items and calculate revenue
        Map<String, Double> revenueByNation = processLineItems(validOrders, targetSuppliers);

        return revenueByNation;
    }

    private Map<String, Double> processLineItems(Set<Integer> validOrders, Set<Integer> targetSuppliers) {
        Map<String, Double> revenue = new HashMap<>();

        if (numThreads == 1) {
            // Single-threaded processing
            processLineItemChunk(lineItems, validOrders, targetSuppliers, revenue);
        } else {
            // Multi-threaded processing
            int chunkSize = Math.max(1, lineItems.size() / numThreads);
            ExecutorService executor = Executors.newFixedThreadPool(numThreads);
            Map<String, Double> globalRevenue = new ConcurrentHashMap<>();

            List<Future<Void>> futures = new ArrayList<>();

            for (int i = 0; i < lineItems.size(); i += chunkSize) {
                int start = i;
                int end = Math.min(i + chunkSize, lineItems.size());
                List<LineItem> chunk = lineItems.subList(start, end);

                Future<Void> future = executor.submit(() -> {
                    Map<String, Double> localRevenue = new HashMap<>();
                    processLineItemChunk(chunk, validOrders, targetSuppliers, localRevenue);

                    // Merge into global map
                    for (Map.Entry<String, Double> entry : localRevenue.entrySet()) {
                        globalRevenue.merge(entry.getKey(), entry.getValue(), Double::sum);
                    }
                    return null;
                });
                futures.add(future);
            }

            // Wait for all threads to complete
            for (Future<Void> future : futures) {
                try {
                    future.get();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            executor.shutdown();
            revenue.putAll(globalRevenue);
        }

        return revenue;
    }

    private void processLineItemChunk(List<LineItem> chunk, Set<Integer> validOrders,
                                    Set<Integer> targetSuppliers, Map<String, Double> revenue) {
        for (LineItem item : chunk) {
            if (validOrders.contains(item.orderKey) && targetSuppliers.contains(item.supplierKey)) {
                Supplier supplier = supplierMap.get(item.supplierKey);
                if (supplier != null) {
                    Nation nation = nationMap.get(supplier.nationKey);
                    if (nation != null) {
                        double itemRevenue = item.extendedPrice * (1 - item.discount);
                        revenue.merge(nation.name, itemRevenue, Double::sum);
                    }
                }
            }
        }
    }

    private void printResults(Map<String, Double> results) {
        System.out.println("=== Results ===");
        System.out.printf("%-20s %15s%n", "Nation", "Revenue");
        System.out.println("-------------------------------------");

        results.entrySet().stream()
            .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
            .forEach(entry ->
                System.out.printf("%-20s %15.2f%n", entry.getKey(), entry.getValue()));
    }

    // Data loading methods
    private void loadRegions() throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(dataPath, "region.tbl"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 2) {
                    Region region = new Region(Integer.parseInt(parts[0]), parts[1]);
                    regionMap.put(region.regionKey, region);
                }
            }
        }
    }

    private void loadNations() throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(dataPath, "nation.tbl"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 3) {
                    Nation nation = new Nation(Integer.parseInt(parts[0]), parts[1], Integer.parseInt(parts[2]));
                    nationMap.put(nation.nationKey, nation);
                }
            }
        }
    }

    private void loadSuppliers() throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(dataPath, "supplier.tbl"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 4) {
                    Supplier supplier = new Supplier(Integer.parseInt(parts[0]), Integer.parseInt(parts[3]));
                    supplierMap.put(supplier.supplierKey, supplier);
                }
            }
        }
    }

    private void loadCustomers() throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(dataPath, "customer.tbl"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 4) {
                    Customer customer = new Customer(Integer.parseInt(parts[0]), Integer.parseInt(parts[3]));
                    customerMap.put(customer.customerKey, customer);
                }
            }
        }
    }

    private void loadOrders() throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(dataPath, "orders.tbl"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 5) {
                    Order order = new Order(
                        Integer.parseInt(parts[0]),
                        Integer.parseInt(parts[1]),
                        LocalDate.parse(parts[4], DATE_FORMATTER)
                    );
                    orderMap.put(order.orderKey, order);
                }
            }
        }
    }

    private void loadLineItems() throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(dataPath, "lineitem.tbl"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 7) {
                    LineItem item = new LineItem(
                        Integer.parseInt(parts[0]),
                        Integer.parseInt(parts[2]),
                        Double.parseDouble(parts[5]),
                        Double.parseDouble(parts[6])
                    );
                    lineItems.add(item);
                }
            }
        }
    }
}
