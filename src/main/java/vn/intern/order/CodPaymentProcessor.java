package vn.intern.order;

public class CodPaymentProcessor extends AbstractPaymentProcessor {

    public CodPaymentProcessor() {
        super("COD");
    }

    @Override
    protected String validate(Order order, long amount) {
        if (amount > 5_000_000) {
            return "COD is limited to 5000000";
        }
        return null;
    }

    @Override
    protected PaymentResult execute(Order order, long amount) {
        long paymentFee = 15_000;
        String transactionId = "COD-" + order.getId();

        return PaymentResult.success(
                paymentFee, transactionId, "AWAITING_DELIVERY");
    }
}
