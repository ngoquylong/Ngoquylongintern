package vn.intern.order;

public class OrderValidator {

    public String validate(Order order) {
        if (order.getItems() == null || order.getItems().isEmpty()) {
            return "no items";
        }

        for (OrderItem item : order.getItems()) {
            if (item.getQuantity() <= 0 || item.getUnitPrice() < 0) {
                return "invalid item " + item.getSku();
            }
        }

        if ("EMAIL".equals(order.getNotifyChannel())
                && (order.getEmail() == null || !order.getEmail().contains("@"))) {
            return "invalid email";
        }

        return null;
    }
}
