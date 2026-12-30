package vn.intern.order;

import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Arrays;

/**
 * Processes an order from start to finish:
 * validation, pricing, promotion, shipping, payment,
 * saving and customer notification.
 */
public class OrderProcessor {

    private static final List<Order> DATABASE = new ArrayList<>();

    private int smsSentToday = 0;

    private final ShippingFeeCalculator shippingFeeCalculator =
            new DefaultShippingFeeCalculator();

    private final List<PaymentProcessor> paymentProcessors;

    public OrderProcessor() {
        this.paymentProcessors = Arrays.asList(
                new CardPaymentProcessor(),
                new MomoPaymentProcessor(),
                new CodPaymentProcessor(),
                new BankTransferPaymentProcessor()
        );
    }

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
        PromotionResult promotion =
                new PromotionService().calculate(order, subtotal);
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
        String method = order.getPaymentMethod();

        PaymentProcessor selectedProcessor = null;
        for (PaymentProcessor processor : paymentProcessors) {
            if (processor.supports(method)) {
                selectedProcessor = processor;
                break;
            }
        }

        if (selectedProcessor == null) {
            return reject(order, "unsupported payment method " + method);
        }

        PaymentResult paymentResult =
                selectedProcessor.process(order, amount);

        if (!paymentResult.isSuccessful()) {
            return reject(order, paymentResult.getError());
        }

        order.setPaymentFee(paymentResult.getPaymentFee());
        order.setTransactionId(paymentResult.getTransactionId());
        order.setStatus(paymentResult.getStatus());
        order.setTotal(amount + paymentResult.getPaymentFee());

        // ---------- 6. Save ----------
        DATABASE.add(order);
        log("Saved order " + order.getId()
                + " with status " + order.getStatus());

        // ---------- 7. Notification ----------
        String message = "Hi " + order.getCustomerName()
                + ", order " + order.getId()
                + " total " + order.getTotal()
                + " VND, status " + order.getStatus() + ".";

        String channel = order.getNotifyChannel();

        if ("EMAIL".equals(channel)) {
            System.out.println("[EMAIL] to=" + order.getEmail()
                    + " subject=\"Order " + order.getId()
                    + " confirmed\" body=\"" + message + "\"");
        } else if ("SMS".equals(channel)) {
            if (order.getPhone() == null
                    || !order.getPhone().matches("0\\d{9}")) {
                log("Cannot send SMS, invalid phone " + order.getPhone());
            } else if (smsSentToday >= 3) {
                log("SMS quota reached, notification skipped for "
                        + order.getId());
            } else {
                String sms = message.length() > 70
                        ? message.substring(0, 67) + "..."
                        : message;

                System.out.println("[SMS] to=" + order.getPhone()
                        + " text=\"" + sms + "\"");
                smsSentToday++;
            }
        } else if ("ZALO".equals(channel)) {
            System.out.println("[ZALO] to=" + order.getPhone()
                    + " text=\"" + message + "\"");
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

    private void log(String text) {
        System.out.println("[LOG] " + text);
    }

    public static List<Order> findAll() {
        return Collections.unmodifiableList(DATABASE);
    }

    public static long walletBalance(String walletId) {
        return MomoPaymentProcessor.walletBalance(walletId);
    }
}
