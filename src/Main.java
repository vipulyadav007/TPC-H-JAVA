public class Main {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("TPC-H Query 5 Java Implementation");
            System.out.println("=================================");
            System.out.println();
            System.out.println("Usage:");
            System.out.println("java -cp build TPCHQuery5 --r_name <region> --start_date <date> --end_date <date> --threads <num> --table_path <path>");
            System.out.println();
            System.out.println("Example:");
            System.out.println("java -cp build TPCHQuery5 --r_name ASIA --start_date 1994-01-01 --end_date 1995-01-01 --threads 4 --table_path ./data");
            System.out.println();
            System.out.println("Available regions: AFRICA, AMERICA, ASIA, EUROPE, MIDDLE EAST");
        } else {
            // Forward to TPCHQuery5
            TPCHQuery5.main(args);
        }
    }
}