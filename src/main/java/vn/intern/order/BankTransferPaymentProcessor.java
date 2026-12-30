package vn.intern.order;

public class BankTransferPaymentProcessor extends AbstractPaymentProcessor {

    public BankTransferPaymentProcessor() {
        super("BANK_TRANSFER");
    }

    @Override
    protected PaymentResult execute(Order order, long amount) {
        long paymentFee = 0;
        String transactionId = "BANK-" + order.getId();

        return PaymentResult.success(
                paymentFee, transactionId, "PENDING_PAYMENT");
    }
}
