package vn.intern.order;

import java.util.HashMap;
import java.util.Map;

public class MomoPaymentProcessor extends AbstractPaymentProcessor {

    private static final Map<String, Long> WALLET_BALANCES = new HashMap<>();

    static {
        WALLET_BALANCES.put("momo-0901", 2_000_000L);
        WALLET_BALANCES.put("momo-0902", 150_000L);
    }

    public MomoPaymentProcessor() {
        super("MOMO");
    }

    @Override
    protected String validate(Order order, long amount) {
        long paymentFee = 1_000;
        Long balance = WALLET_BALANCES.get(order.getWalletId());

        if (balance == null || balance < amount + paymentFee) {
            return "wallet " + order.getWalletId()
                    + " has not enough balance";
        }

        return null;
    }

    @Override
    protected PaymentResult execute(Order order, long amount) {
        long paymentFee = 1_000;
        String walletId = order.getWalletId();
        long balance = WALLET_BALANCES.get(walletId);

        WALLET_BALANCES.put(walletId, balance - amount - paymentFee);

        String transactionId =
                "MOMO-" + walletId + "-" + order.getId();

        return PaymentResult.success(
                paymentFee, transactionId, "PAID");
    }

    public static long walletBalance(String walletId) {
        return WALLET_BALANCES.getOrDefault(walletId, 0L);
    }
}
