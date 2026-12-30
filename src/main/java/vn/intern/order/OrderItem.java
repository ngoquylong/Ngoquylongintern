package vn.intern.order;

public class OrderItem {

    private final String sku;
    private final String name;
    private final long unitPrice;   // VND
    private final int quantity;
    private final int weightGram;   // weight of one unit

    public OrderItem(String sku, String name, long unitPrice, int quantity, int weightGram) {
        this.sku = sku;
        this.name = name;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.weightGram = weightGram;
    }

    public String getSku() { return sku; }
    public String getName() { return name; }
    public long getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public int getWeightGram() { return weightGram; }
}
