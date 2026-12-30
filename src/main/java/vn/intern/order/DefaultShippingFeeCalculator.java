package vn.intern.order;

public class DefaultShippingFeeCalculator implements ShippingFeeCalculator {

    @Override
    public ShippingResult calculate(
            Order order,
            int totalWeight,
            long subtotal,
            long discount,
            boolean freeShip
    ) {
        long shipping;
        String carrier = order.getCarrier();

        if ("GHN".equals(carrier)) {
            shipping = 22_000;
            if (totalWeight > 1000) {
                shipping += ((totalWeight - 1000 + 499) / 500) * 5_000L;
            }
        } else if ("GHTK".equals(carrier)) {
            shipping = 18_000 + (totalWeight / 1000) * 4_000L;
        } else if ("VIETTEL_POST".equals(carrier)) {
            shipping = totalWeight <= 2000 ? 25_000 : 40_000;
        } else {
            return new ShippingResult(
                    false, 0, "unsupported carrier " + carrier);
        }

        if ("OUTER_CITY".equals(order.getRegion())) {
            shipping = shipping * 3 / 2;
        } else if ("REMOTE".equals(order.getRegion())) {
            shipping = shipping * 2;
        }

        if (freeShip) {
            shipping = shipping > 30_000 ? shipping - 30_000 : 0;
        }

        if (subtotal - discount >= 1_000_000) {
            shipping = 0;
        }

        return new ShippingResult(true, shipping, null);
    }
}
