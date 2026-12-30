package vn.intern.order;

public class SmsNotificationSender extends AbstractNotificationSender {

    private int smsSentToday = 0;

    public SmsNotificationSender() {
        super("SMS");
    }

    @Override
    protected void deliver(Order order, String message) {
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
    }
}
