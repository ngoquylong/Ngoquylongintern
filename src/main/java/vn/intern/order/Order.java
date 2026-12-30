package vn.intern.order;

import java.time.LocalDate;
import java.util.List;

public class Order {

    // Input
    private final String id;
    private final String customerName;
    private final String email;
    private final String phone;
    private final List<OrderItem> items;
    private final LocalDate orderDate;
    private String promoCode;       // SALE10, VIP50K, FREESHIP, BLACKFRIDAY or null
    private String carrier;         // GHN, GHTK, VIETTEL_POST
    private String region;          // INNER_CITY, OUTER_CITY, REMOTE
    private String paymentMethod;   // CARD, MOMO, COD, BANK_TRANSFER
    private String cardNumber;      // CARD only
    private String walletId;        // MOMO only
    private String notifyChannel;   // EMAIL, SMS, ZALO

    // Filled in by OrderProcessor
    private long subtotal;
    private long discount;
    private long shippingFee;
    private long paymentFee;
    private long total;
    private String transactionId;
    private String status = "NEW";

    public Order(String id, String customerName, String email, String phone,
                 List<OrderItem> items, LocalDate orderDate) {
        this.id = id;
        this.customerName = customerName;
        this.email = email;
        this.phone = phone;
        this.items = items;
        this.orderDate = orderDate;
    }

    public Order promo(String code) { this.promoCode = code; return this; }
    public Order ship(String carrier, String region) { this.carrier = carrier; this.region = region; return this; }
    public Order payByCard(String cardNumber) { this.paymentMethod = "CARD"; this.cardNumber = cardNumber; return this; }
    public Order payByMomo(String walletId) { this.paymentMethod = "MOMO"; this.walletId = walletId; return this; }
    public Order pay(String method) { this.paymentMethod = method; return this; }
    public Order notifyBy(String channel) { this.notifyChannel = channel; return this; }

    public String getId() { return id; }
    public String getCustomerName() { return customerName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public List<OrderItem> getItems() { return items; }
    public LocalDate getOrderDate() { return orderDate; }
    public String getPromoCode() { return promoCode; }
    public String getCarrier() { return carrier; }
    public String getRegion() { return region; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getCardNumber() { return cardNumber; }
    public String getWalletId() { return walletId; }
    public String getNotifyChannel() { return notifyChannel; }

    public long getSubtotal() { return subtotal; }
    public void setSubtotal(long subtotal) { this.subtotal = subtotal; }
    public long getDiscount() { return discount; }
    public void setDiscount(long discount) { this.discount = discount; }
    public long getShippingFee() { return shippingFee; }
    public void setShippingFee(long shippingFee) { this.shippingFee = shippingFee; }
    public long getPaymentFee() { return paymentFee; }
    public void setPaymentFee(long paymentFee) { this.paymentFee = paymentFee; }
    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
