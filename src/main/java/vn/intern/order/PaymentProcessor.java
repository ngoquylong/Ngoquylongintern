package vn.intern.order;

public interface PaymentProcessor {
    boolean supports(String method);

    PaymentResult process(Order order, long amount);
}
