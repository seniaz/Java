package workshop.task_3_1;

/**
 * Created by olenasyrota on 6/29/16.
 */
public class ProductPrice {
    private final String shopName;
    private final double price;
    private final double taxPercent;
    private final double promoDiscount;
    private double finalPrice;

    public ProductPrice(String shopName, double price, double taxPercent, double promoDiscount) {
        this.shopName = shopName;
        this.price = price;
        this.taxPercent = taxPercent;
        this.promoDiscount = promoDiscount;
    }

    public String getShopName() {
        return shopName;
    }

    public double getFinalPrice() {
        return finalPrice;
    }

    public void calculateFinalPrice() {
        finalPrice = price - price * taxPercent + price * promoDiscount;
    }

    @Override
    public String toString() {
        return String.format(java.util.Locale.US, "%-15s price %7.2f  final price %7.2f",
                shopName, price, finalPrice);
    }
}
