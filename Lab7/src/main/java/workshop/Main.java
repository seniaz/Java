package workshop;

import workshop.task_1_1.AbbrivationBuilder;
import workshop.task_1_2.Factorial;
import workshop.task_2_1.Developer;
import workshop.task_2_1.DeveloperService;
import workshop.task_2_2.Company;
import workshop.task_2_2.Customer;
import workshop.task_2_2.LineItem;
import workshop.task_2_2.Order;
import workshop.task_2_2.Supplier;
import workshop.task_3_1.BestPriceFinder;
import workshop.task_3_1.ProductPrice;
import workshop.task_3_1.Shop;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiFunction;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

/**
 * Lab 7, Hard Task: демонстрація всіх завдань lambdaworkshop.
 * Запуск без аргументів показує завдання 1.1–2.2, з аргументом "prices" – завдання 3.1.
 */
public class Main {

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("prices")) {
            task31();
            return;
        }
        System.out.println("=== Lab 7 (Hard): Lambda workshop ===");
        task11();
        task12();
        task21();
        task22();
    }

    private static void task11() {
        System.out.println("\n--- Task 1.1: abbreviation ---");
        List<List<String>> inputs = List.of(
                List.of("Name", "Petronomics", "Surname"),
                Arrays.asList("Name", null, "Surname"),
                List.of("Name", "", "Surname"),
                List.of("Java", "Virtual", "Machine"));
        inputs.forEach(list -> System.out.println(list + " -> " + AbbrivationBuilder.build(list)));
    }

    private static void task12() {
        System.out.println("\n--- Task 1.2: factorial without recursion ---");
        LongStream.of(0, 1, 5, 10, 20).forEach(n -> System.out.printf(
                "%2d! = %-20d (rangeClosed) %-20d (iterate)%n",
                n, Factorial.factorial(n), Factorial.factorialIterate(n)));
        try {
            Factorial.factorial(21);
        } catch (IllegalArgumentException e) {
            System.out.println("21! -> " + e.getMessage());
        }
    }

    private static void task21() {
        System.out.println("\n--- Task 2.1: team languages ---");
        Developer polyglot = new Developer("esoteric");
        List.of("clojure", "scala", "groovy", "go").forEach(polyglot::add);
        Developer busy = new Developer("pragmatic");
        List.of("java", "javascript", "go").forEach(busy::add);

        System.out.println("esoteric:  " + polyglot.getLanguages());
        System.out.println("pragmatic: " + busy.getLanguages());
        System.out.println("team:      " + DeveloperService.getLanguages(List.of(polyglot, busy)));
    }

    private static void task22() {
        System.out.println("\n--- Task 2.2: company domain ---");
        Company company = buildCompany();

        List<String> supplierNames = Arrays.stream(company.getSuppliers())
                .map(Supplier::getName)
                .collect(Collectors.toList());
        System.out.println("Suppliers: " + supplierNames);

        long moreThanTwo = Arrays.stream(company.getSuppliers())
                .filter(s -> s.getItemNames().length > 2)
                .count();
        System.out.println("Suppliers with more than 2 items: " + moreThanTwo);

        System.out.println("All orders: " + company.getOrders());
        company.getCustomers().forEach(c -> System.out.printf(
                "%-17s total = %7.2f, most expensive item = %6.2f%n",
                c, c.getTotalOrderValue(), c.getMostExpensiveItemValue()));

        Map<String, Double> byCity = company.getCustomers().stream()
                .collect(Collectors.groupingBy(Customer::getCity, TreeMap::new,
                        Collectors.summingDouble(Customer::getTotalOrderValue)));
        System.out.println("Total by city: " + byCity);

        Map<Double, List<String>> byMostExpensive = company.getCustomers().stream()
                .collect(Collectors.groupingBy(Customer::getMostExpensiveItemValue, TreeMap::new,
                        Collectors.mapping(Customer::getName, Collectors.toList())));
        System.out.println("Customers by most expensive item: " + byMostExpensive);
        System.out.println("getCustomerNamed(\"Mary\"): " + company.getCustomerNamed("Mary"));
    }

    private static void task31() {
        System.out.println("=== Lab 7 (Hard), Task 3.1: best price finder ===");
        System.out.println("5 shops, each answers in 1000 ms, CPU cores: "
                + Runtime.getRuntime().availableProcessors());

        Map<String, BiFunction<List<Shop>, String, List<ProductPrice>>> finders = new java.util.LinkedHashMap<>();
        finders.put("Sequential", BestPriceFinder::findPricesSequential);
        finders.put("Parallel", BestPriceFinder::findPricesParallel);
        finders.put("Future", BestPriceFinder::findPricesFuture);
        finders.put("FutureAsync", BestPriceFinder::findPricesFutureAsync);

        finders.forEach((name, finder) -> {
            long start = System.nanoTime();
            List<ProductPrice> prices = finder.apply(shops(), "myPhone27S");
            long ms = (System.nanoTime() - start) / 1_000_000;
            System.out.printf("%-12s %5d ms   best: %s%n", name, ms, BestPriceFinder.findBestPrice(prices));
        });
    }

    private static List<Shop> shops() {
        return Arrays.asList(new Shop("BestPrice"), new Shop("LetsSaveBig"),
                new Shop("MyFavoriteShop"), new Shop("BuyItAll"), new Shop("ShopEasy"));
    }

    /** Ті самі дані, що й у тестовому CompanyDomain. */
    private static Company buildCompany() {
        Company company = new Company("Bloggs Shed Supplies");
        company.addSupplier(new Supplier("Shedtastic", new String[]{"shed", "big shed", "huge shed"}));
        company.addSupplier(new Supplier("Splendid Crocks", new String[]{"cup", "saucer", "bowl"}));
        company.addSupplier(new Supplier("Annoying Pets", new String[]{"dog", "cat", "goldfish"}));
        company.addSupplier(new Supplier("Gnomes 'R' Us", new String[]{"gnome"}));
        company.addSupplier(new Supplier("Furniture Hamlet", new String[]{"table", "sofa", "chair"}));
        company.addSupplier(new Supplier("SFD", new String[]{"sofa", "chair"}));
        company.addSupplier(new Supplier("Doxins", new String[]{"kettle", "plasma screen", "sandwich toaster"}));

        Order.resetNextOrderNumber();
        Order fredOrder = new Order();
        fredOrder.addLineItem(new LineItem("shed", 50.0));
        fredOrder.addLineItems("cup", 1.5, 3).addLineItems("saucer", 1.0, 3);
        fredOrder.addLineItem(new LineItem("chair", 12.50));
        fredOrder.addLineItem(new LineItem("table", 1.0));
        Customer fred = new Customer("Fred", "London");
        fred.addOrder(fredOrder);
        company.addCustomer(fred);

        Order maryOrder = new Order();
        maryOrder.addLineItem(new LineItem("cat", 150.0));
        maryOrder.addLineItem(new LineItem("big shed", 500.0));
        maryOrder.addLineItems("cup", 1.5, 4).addLineItems("saucer", 1.5, 4);
        maryOrder.addLineItem(new LineItem("sofa", 120.0));
        maryOrder.addLineItem(new LineItem("dog", 75.0));
        Customer mary = new Customer("Mary", "Liphook");
        mary.addOrder(maryOrder);
        company.addCustomer(mary);

        Order billOrder1 = new Order();
        billOrder1.addLineItem(new LineItem("shed", 50.0));
        billOrder1.addLineItems("gnome", 7.50, 43);
        Order billOrder2 = new Order();
        billOrder2.addLineItem(new LineItem("bowl", 1.25));
        billOrder2.addLineItem(new LineItem("goldfish", 0.50));
        Order billOrder3 = new Order();
        billOrder3.addLineItem(new LineItem("table", 1.0));
        Customer bill = new Customer("Bill", "London");
        bill.addOrder(billOrder1);
        bill.addOrder(billOrder2);
        bill.addOrder(billOrder3);
        company.addCustomer(bill);
        return company;
    }
}
