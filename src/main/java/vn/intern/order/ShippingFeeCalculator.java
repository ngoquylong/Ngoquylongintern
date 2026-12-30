package vn.intern.order;

public interface ShippingFeeCalculator {
    ShippingResult calculate(
            Order order,
            int totalWeight,
            long subtotal,
            long discount,
            boolean freeShip
    );
}
