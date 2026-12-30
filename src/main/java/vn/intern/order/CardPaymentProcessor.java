package vn.intern.order;

public class CardPaymentProcessor extends AbstractPaymentProcessor {

    public CardPaymentProcessor() {
        super("CARD");
    }

    @Override
    protected String validate(Order order, long amount) {
        String card = order.getCardNumber();
        if (card == null || !luhnValid(card)) {
            return "invalid card number";
        }
        return null;
    }

    @Override
    protected PaymentResult execute(Order order, long amount) {
        String card = order.getCardNumber();
        long paymentFee = amount * 2 / 100;
        String transactionId =
                "CARD-" + card.substring(card.length() - 4) + "-" + order.getId();

        return PaymentResult.success(
                paymentFee, transactionId, "PAID");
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
}
