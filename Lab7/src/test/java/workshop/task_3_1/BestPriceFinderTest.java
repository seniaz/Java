package workshop.task_3_1;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;

import static org.junit.Assert.assertEquals;

/**
 * Created by olenasyrota on 6/28/16.
 */
public class BestPriceFinderTest {

    private static final String PRODUCT = "myPhone27S";

    private final List<Shop> shops = Arrays.asList(new Shop("BestPrice"),
            new Shop("LetsSaveBig"),
            new Shop("MyFavoriteShop"),
            new Shop("BuyItAll"),
            new Shop("ShopEasy"));

    /** Спільна частина всіх тестів: замір часу, виведення цін і перевірка кількості результатів. */
    private void measure(String title, BiFunction<List<Shop>, String, List<ProductPrice>> finder) {
        long start = System.nanoTime();
        List<ProductPrice> res = finder.apply(shops, PRODUCT);
        long duration = (System.nanoTime() - start) / 1_000_000;
        System.out.println(title + " done in " + duration + " msecs");
        res.forEach(System.out::println);
        System.out.println("Best: " + BestPriceFinder.findBestPrice(res));
        System.out.println();
        assertEquals(shops.size(), res.size());
    }

    @Test
    public void findPricesSequential() {
        measure("Sequential", BestPriceFinder::findPricesSequential);
    }

    @Test
    public void findPricesParallel() {
        measure("Parallel", BestPriceFinder::findPricesParallel);
    }

    @Test
    public void findPricesFuture() {
        measure("Future", BestPriceFinder::findPricesFuture);
    }

    @Test
    public void findPricesFutureAsync() {
        measure("FutureAsync", BestPriceFinder::findPricesFutureAsync);
    }
}
