package vn.intern.order;

public class ZaloNotificationSender extends AbstractNotificationSender {

    public ZaloNotificationSender() {
        super("ZALO");
    }

    @Override
    protected void deliver(Order order, String message) {
        System.out.println("[ZALO] to=" + order.getPhone()
                + " text=\"" + message + "\"");
    }
}
