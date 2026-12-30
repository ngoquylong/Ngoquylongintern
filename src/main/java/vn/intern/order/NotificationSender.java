package vn.intern.order;

public interface NotificationSender {
    boolean supports(String channel);

    void send(Order order);
}
