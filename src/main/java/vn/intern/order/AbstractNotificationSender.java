package vn.intern.order;

public abstract class AbstractNotificationSender
        implements NotificationSender {

    private final String channel;

    protected AbstractNotificationSender(String channel) {
        this.channel = channel;
    }

    @Override
    public final boolean supports(String channel) {
        return this.channel.equals(channel);
    }

    @Override
    public final void send(Order order) {
        String message = "Hi " + order.getCustomerName()
                + ", order " + order.getId()
                + " total " + order.getTotal()
                + " VND, status " + order.getStatus() + ".";

        deliver(order, message);
    }

    protected abstract void deliver(Order order, String message);

    protected void log(String text) {
        System.out.println("[LOG] " + text);
    }
}
