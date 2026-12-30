package vn.intern.order;

import java.time.LocalDate;
import java.time.Month;

public class PromotionService {

    public PromotionResult calculate(Order order, long subtotal) {
        long discount = 0;
        boolean freeShip = false;
        String code = order.getPromoCode();

        if (code != null) {
            if (code.equals("SALE10")) {
                discount = subtotal * 10 / 100;
                if (discount > 100_000) {
                    discount = 100_000;
                }
            } else if (code.equals("VIP50K")) {
                if (subtotal >= 500_000) {
                    discount = 50_000;
                } else {
                    log("VIP50K needs a subtotal of at least 500000, code ignored");
                }
            } else if (code.equals("FREESHIP")) {
                freeShip = true;
            } else if (code.equals("BLACKFRIDAY")) {
                LocalDate date = order.getOrderDate();
                if (date.getMonth() == Month.NOVEMBER
                        && date.getDayOfMonth() >= 27
                        && date.getDayOfMonth() <= 29) {
                    discount = subtotal * 30 / 100;
                } else {
                    log("BLACKFRIDAY is only valid from 27 to 29 November, code ignored");
                }
            } else {
                log("Unknown promo code " + code + ", ignored");
            }
        }

        return new PromotionResult(discount, freeShip);
    }

    private void log(String text) {
        System.out.println("[LOG] " + text);
    }
}
