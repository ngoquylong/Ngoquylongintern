package vn.intern.order;

public class PaymentResult {
    private final boolean successful;
    private final long paymentFee;
    private final String transactionId;
    private final String status;
    private final String error;

    private PaymentResult(
            boolean successful,
            long paymentFee,
            String transactionId,
            String status,
            String error
    ) {
        this.successful = successful;
        this.paymentFee = paymentFee;
        this.transactionId = transactionId;
        this.status = status;
        this.error = error;
    }

    public static PaymentResult success(
            long paymentFee,
            String transactionId,
            String status
    ) {
        return new PaymentResult(
                true, paymentFee, transactionId, status, null);
    }

    public static PaymentResult failure(String error) {
        return new PaymentResult(false, 0, null, null, error);
    }

    public boolean isSuccessful() {
        return successful;
    }

    public long getPaymentFee() {
        return paymentFee;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }
}
