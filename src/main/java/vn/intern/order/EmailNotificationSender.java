package vn.intern.order;

public class EmailNotificationSender extends AbstractNotificationSender {

    public EmailNotificationSender() {
        super("EMAIL");
    }

    @Override
    protected void deliver(Order order, String message) {
        System.out.println("[EMAIL] to=" + order.getEmail()
                + " subject=\"Order " + order.getId()
                + " confirmed\" body=\"" + message + "\"");
    }
}
