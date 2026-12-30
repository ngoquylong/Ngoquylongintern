package vn.intern.order;

public class OrderPricingService {

    public long calculateSubtotal(Order order) {
        long subtotal = 0;
        for (OrderItem item : order.getItems()) {
            subtotal += item.getUnitPrice() * item.getQuantity();
        }
        return subtotal;
    }

    public int calculateTotalWeight(Order order) {
        int totalWeight = 0;
        for (OrderItem item : order.getItems()) {
            totalWeight += item.getWeightGram() * item.getQuantity();
        }
        return totalWeight;
    }
}
