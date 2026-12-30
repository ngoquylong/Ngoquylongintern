package vn.intern.order;

import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Processes an order from start to finish: validation, promotion, shipping fee,
 * payment, saving and customer notification.
 *
 * Starter code for the SOLID refactoring exercise. Everything sits in one class on purpose.
 * Rule of the exercise: behavior must not change. After refactoring, OrderProcessorDemo
 * must print exactly what expected-output.txt contains.
 */
public class OrderProcessor {

    private static final List<Order> DATABASE = new ArrayList<>();
    private static final Map<String, Long> WALLET_BALANCES = new HashMap<>();

    static {
        WALLET_BALANCES.put("momo-0901", 2_000_000L);
        WALLET_BALANCES.put("momo-0902", 150_000L);
    }

    private int smsSentToday = 0;
    private final ShippingFeeCalculator shippingFeeCalculator =
        new DefaultShippingFeeCalculator();

    public boolean process(Order order) {
        log("Processing order " + order.getId());

        // ---------- 1. Validation ----------
String validationError = new OrderValidator().validate(order);
if (validationError != null) {
    return reject(order, validationError);
}

        // ---------- 2. Subtotal and weight ----------
OrderPricingService pricingService = new OrderPricingService();
long subtotal = pricingService.calculateSubtotal(order);
int totalWeight = pricingService.calculateTotalWeight(order);
order.setSubtotal(subtotal);

        // ---------- 3. Promotion ----------
PromotionResult promotion = new PromotionService().calculate(order, subtotal);
long discount = promotion.getDiscount();
boolean freeShip = promotion.isFreeShip();
order.setDiscount(discount);

        // ---------- 4. Shipping fee ----------
ShippingResult shippingResult = shippingFeeCalculator.calculate(
        order, totalWeight, subtotal, discount, freeShip);

if (!shippingResult.isSupported()) {
    return reject(order, shippingResult.getError());
}

long shipping = shippingResult.getFee();
order.setShippingFee(shipping);

        // ---------- 5. Payment ----------
        long amount = subtotal - discount + shipping;
        long paymentFee;
        String method = order.getPaymentMethod();
        if ("CARD".equals(method)) {
            String card = order.getCardNumber();
            if (card == null || !luhnValid(card)) {
                return reject(order, "invalid card number");
            }
            paymentFee = amount * 2 / 100;
            order.setTransactionId("CARD-" + card.substring(card.length() - 4) + "-" + order.getId());
            order.setStatus("PAID");
        } else if ("MOMO".equals(method)) {
            paymentFee = 1_000;
            Long balance = WALLET_BALANCES.get(order.getWalletId());
            if (balance == null || balance < amount + paymentFee) {
                return reject(order, "wallet " + order.getWalletId() + " has not enough balance");
            }
            WALLET_BALANCES.put(order.getWalletId(), balance - amount - paymentFee);
            order.setTransactionId("MOMO-" + order.getWalletId() + "-" + order.getId());
            order.setStatus("PAID");
        } else if ("COD".equals(method)) {
            if (amount > 5_000_000) {
                return reject(order, "COD is limited to 5000000");
            }
            paymentFee = 15_000;
            order.setTransactionId("COD-" + order.getId());
            order.setStatus("AWAITING_DELIVERY");
        } else if ("BANK_TRANSFER".equals(method)) {
            paymentFee = 0;
            order.setTransactionId("BANK-" + order.getId());
            order.setStatus("PENDING_PAYMENT");
        } else {
            return reject(order, "unsupported payment method " + method);
        }
        order.setPaymentFee(paymentFee);
        order.setTotal(amount + paymentFee);

        // ---------- 6. Save ----------
        DATABASE.add(order);
        log("Saved order " + order.getId() + " with status " + order.getStatus());

        // ---------- 7. Notification ----------
        String message = "Hi " + order.getCustomerName() + ", order " + order.getId()
                + " total " + order.getTotal() + " VND, status " + order.getStatus() + ".";
        String channel = order.getNotifyChannel();
        if ("EMAIL".equals(channel)) {
            System.out.println("[EMAIL] to=" + order.getEmail() + " subject=\"Order " + order.getId()
                    + " confirmed\" body=\"" + message + "\"");
        } else if ("SMS".equals(channel)) {
            if (order.getPhone() == null || !order.getPhone().matches("0\\d{9}")) {
                log("Cannot send SMS, invalid phone " + order.getPhone());
            } else if (smsSentToday >= 3) {
                log("SMS quota reached, notification skipped for " + order.getId());
            } else {
                String sms = message.length() > 70 ? message.substring(0, 67) + "..." : message;
                System.out.println("[SMS] to=" + order.getPhone() + " text=\"" + sms + "\"");
                smsSentToday++;
            }
        } else if ("ZALO".equals(channel)) {
            System.out.println("[ZALO] to=" + order.getPhone() + " text=\"" + message + "\"");
        } else {
            log("No notification channel for order " + order.getId());
        }
        return true;
    }

    private boolean reject(Order order, String reason) {
        order.setStatus("REJECTED");
        log("Order " + order.getId() + " rejected: " + reason);
        return false;
    }

    private boolean luhnValid(String number) {
        int sum = 0;
        boolean doubleIt = false;
        for (int i = number.length() - 1; i >= 0; i--) {
            char c = number.charAt(i);
            if (!Character.isDigit(c)) {
                return false;
            }
            int digit = c - '0';
            if (doubleIt) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
            doubleIt = !doubleIt;
        }
        return number.length() >= 12 && sum % 10 == 0;
    }

    private void log(String text) {
        System.out.println("[LOG] " + text);
    }

    public static List<Order> findAll() {
        return Collections.unmodifiableList(DATABASE);
    }

    public static long walletBalance(String walletId) {
        return WALLET_BALANCES.getOrDefault(walletId, 0L);
    }
}
