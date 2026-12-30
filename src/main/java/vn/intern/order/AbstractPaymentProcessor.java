package vn.intern.order;

public abstract class AbstractPaymentProcessor
        implements PaymentProcessor {

    private final String method;

    protected AbstractPaymentProcessor(String method) {
        this.method = method;
    }

    @Override
    public final boolean supports(String method) {
        return this.method.equals(method);
    }

    @Override
    public final PaymentResult process(Order order, long amount) {
        String error = validate(order, amount);
        if (error != null) {
            return PaymentResult.failure(error);
        }

        return execute(order, amount);
    }

    protected String validate(Order order, long amount) {
        return null;
    }

    protected abstract PaymentResult execute(Order order, long amount);
}
