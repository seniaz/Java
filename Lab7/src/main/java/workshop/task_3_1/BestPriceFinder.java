package workshop.task_3_1;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Task 3.1: пошук ціни в 5 магазинах (кожен відповідає 1 с) чотирма способами.
 * Based on chapter 11 of "Java 8 in Action: Lambdas, Streams and functional-style programming".
 */
public class BestPriceFinder {

    private static final double TAX = 0.08;
    private static final double PROMO = 0.05;

    private static final Function<ProductPrice, ProductPrice> FINALPRICER =
            price -> { price.calculateFinalPrice(); return price; };

    /** Запит ціни в магазині: (магазин, товар) -> ProductPrice. */
    private static final BiFunction<Shop, String, ProductPrice> SHOP_PRICER =
            (shop, product) -> new ProductPrice(shop.getName(), shop.getPrice(product), TAX, PROMO);

    /** Анонімний клас ThreadFactory замінено на lambda. */
    private static final ThreadFactory DAEMON_THREADS = runnable -> {
        Thread t = new Thread(runnable);
        t.setDaemon(true);
        return t;
    };

    public static List<ProductPrice> findPricesSequential(List<Shop> shops, String product) {
        return shops.stream()
                .map(shop -> SHOP_PRICER.andThen(FINALPRICER).apply(shop, product))
                .collect(Collectors.toList());
    }

    public static List<ProductPrice> findPricesParallel(List<Shop> shops, String product) {
        return shops.parallelStream()
                .map(shop -> SHOP_PRICER.andThen(FINALPRICER).apply(shop, product))
                .collect(Collectors.toList());
    }

    public static List<ProductPrice> findPricesFuture(List<Shop> shops, String product) {
        ExecutorService executor = Executors.newFixedThreadPool(shops.size(), DAEMON_THREADS);
        try {
            List<CompletableFuture<ProductPrice>> priceFutures = shops.stream()
                    .map(shop -> CompletableFuture
                            .supplyAsync(() -> SHOP_PRICER.apply(shop, product), executor)
                            .thenApply(FINALPRICER))
                    .collect(Collectors.toList());

            // join окремим stream: інакше кожен запит чекав би попередній
            return priceFutures.stream()
                    .map(CompletableFuture::join)
                    .collect(Collectors.toList());
        } finally {
            executor.shutdown();
        }
    }

    public static List<ProductPrice> findPricesFutureAsync(List<Shop> shops, String product) {
        ExecutorService executorPrice = Executors.newFixedThreadPool(shops.size(), DAEMON_THREADS);
        ExecutorService executorFinalPrice = Executors.newFixedThreadPool(shops.size(), DAEMON_THREADS);
        try {
            List<CompletableFuture<ProductPrice>> priceFutures = shops.stream()
                    .map(shop -> CompletableFuture
                            .supplyAsync(() -> SHOP_PRICER.apply(shop, product), executorPrice)
                            .thenApplyAsync(FINALPRICER, executorFinalPrice))
                    .collect(Collectors.toList());

            return priceFutures.stream()
                    .map(CompletableFuture::join)
                    .collect(Collectors.toList());
        } finally {
            executorPrice.shutdown();
            executorFinalPrice.shutdown();
        }
    }

    /** Найнижча фінальна ціна серед отриманих. */
    public static ProductPrice findBestPrice(List<ProductPrice> prices) {
        return prices.stream()
                .min(Comparator.comparingDouble(ProductPrice::getFinalPrice))
                .orElseThrow();
    }
}
