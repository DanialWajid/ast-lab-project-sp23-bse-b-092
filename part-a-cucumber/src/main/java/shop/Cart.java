package shop;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class Cart {

    public static final int MAX_QUANTITY_PER_ITEM = 10;
    public static final BigDecimal STANDARD_SHIPPING = new BigDecimal("5.00");
    public static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("50.00");
    public static final BigDecimal SAVE20_THRESHOLD = new BigDecimal("100.00");

    private static final Map<String, BigDecimal> CATALOGUE;

    static {
        Map<String, BigDecimal> prices = new LinkedHashMap<>();
        prices.put("Pen", new BigDecimal("2.00"));
        prices.put("Notebook", new BigDecimal("5.00"));
        prices.put("Backpack", new BigDecimal("40.00"));
        prices.put("Headphones", new BigDecimal("60.00"));
        CATALOGUE = Collections.unmodifiableMap(prices);
    }

    private final Map<String, Integer> items = new LinkedHashMap<>();
    private String discountCode;

    public void addItem(String itemName, int quantity) {
        if (!CATALOGUE.containsKey(itemName)) {
            throw new IllegalArgumentException("Unknown item: " + itemName);
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        int currentQuantity = items.getOrDefault(itemName, 0);
        if (currentQuantity + quantity > MAX_QUANTITY_PER_ITEM) {
            throw new IllegalArgumentException("Cannot add more than 10 units of an item");
        }
        items.put(itemName, currentQuantity + quantity);
    }

    public void removeItem(String itemName) {
        items.remove(itemName);
    }

    public void applyDiscountCode(String code) {
        if ("SAVE10".equals(code) || "SAVE20".equals(code)) {
            this.discountCode = code;
            return;
        }
        throw new IllegalArgumentException("Invalid code");
    }

    public int getQuantity(String itemName) {
        return items.getOrDefault(itemName, 0);
    }

    public boolean containsItem(String itemName) {
        return items.containsKey(itemName);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public BigDecimal getSubtotal() {
        BigDecimal subtotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            BigDecimal unitPrice = CATALOGUE.get(entry.getKey());
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(entry.getValue()));
            subtotal = subtotal.add(lineTotal);
        }
        return subtotal.setScale(2, RoundingMode.HALF_UP);
    }

    public double getDiscountPercentage() {
        if ("SAVE10".equals(discountCode)) {
            return 10.0;
        }
        if ("SAVE20".equals(discountCode) && getSubtotal().compareTo(SAVE20_THRESHOLD) >= 0) {
            return 20.0;
        }
        return 0.0;
    }

    public BigDecimal getDiscountedSubtotal() {
        BigDecimal subtotal = getSubtotal();
        double discountPercent = getDiscountPercentage();
        if (discountPercent == 0.0) {
            return subtotal;
        }
        BigDecimal factor = BigDecimal.ONE.subtract(
                BigDecimal.valueOf(discountPercent).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)
        );
        return subtotal.multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getShippingCost() {
        if (isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        if (getDiscountedSubtotal().compareTo(FREE_SHIPPING_THRESHOLD) >= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return STANDARD_SHIPPING;
    }

    public BigDecimal getTotal() {
        if (isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return getDiscountedSubtotal().add(getShippingCost()).setScale(2, RoundingMode.HALF_UP);
    }

    public void clear() {
        items.clear();
        discountCode = null;
    }
}
