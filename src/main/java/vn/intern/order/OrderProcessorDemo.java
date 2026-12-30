package vn.intern.order;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;

/**
 * Runs a fixed set of orders through OrderProcessor.
 * Its output is the reference: after refactoring it must match expected-output.txt line by line.
 */
public class OrderProcessorDemo {

    public static void main(String[] args) {
        OrderProcessor processor = new OrderProcessor();
        LocalDate normalDay = LocalDate.of(2026, 10, 15);

        // 1. SALE10 + GHN 2.3 kg inner city + valid card + email
        processor.process(new Order("ORD-001", "An", "an@example.com", "0901000001",
                Arrays.asList(new OrderItem("KB-01", "Keyboard", 450_000, 1, 1200),
                        new OrderItem("MS-01", "Mouse", 180_000, 2, 550)), normalDay)
                .promo("SALE10").ship("GHN", "INNER_CITY").payByCard("4539578763621486").notifyBy("EMAIL"));

        // 2. FREESHIP + GHTK outer city + MoMo + SMS (message longer than 70 chars)
        processor.process(new Order("ORD-002", "Tran Nguyen Thanh Binh", null, "0912000002",
                Collections.singletonList(new OrderItem("BK-07", "Clean Code book", 320_000, 1, 800)), normalDay)
                .promo("FREESHIP").ship("GHTK", "OUTER_CITY").payByMomo("momo-0901").notifyBy("SMS"));

        // 3. VIP50K below the minimum + Viettel Post remote + COD + Zalo
        processor.process(new Order("ORD-003", "Chi", null, "0923000003",
                Collections.singletonList(new OrderItem("CB-02", "USB-C cable", 90_000, 3, 100)), normalDay)
                .promo("VIP50K").ship("VIETTEL_POST", "REMOTE").pay("COD").notifyBy("ZALO"));

        // 4. BLACKFRIDAY on 28 Nov, big order ships free + bank transfer + email
        processor.process(new Order("ORD-004", "Dung", "dung@example.com", "0934000004",
                Collections.singletonList(new OrderItem("MN-27", "27-inch monitor", 4_200_000, 1, 6500)),
                LocalDate.of(2026, 11, 28))
                .promo("BLACKFRIDAY").ship("GHN", "OUTER_CITY").pay("BANK_TRANSFER").notifyBy("EMAIL"));

        // 5. BLACKFRIDAY out of date + wallet without enough balance -> rejected
        processor.process(new Order("ORD-005", "Giang", null, "0945000005",
                Collections.singletonList(new OrderItem("HP-03", "Headphones", 600_000, 1, 300)), normalDay)
                .promo("BLACKFRIDAY").ship("GHTK", "INNER_CITY").payByMomo("momo-0902").notifyBy("SMS"));

        // 6. Card number fails the Luhn check -> rejected
        processor.process(new Order("ORD-006", "Hoa", "hoa@example.com", "0956000006",
                Collections.singletonList(new OrderItem("PB-10", "Power bank", 350_000, 1, 250)), normalDay)
                .ship("GHN", "INNER_CITY").payByCard("4539578763621487").notifyBy("EMAIL"));

        // 7. Unknown carrier -> rejected
        processor.process(new Order("ORD-007", "Khanh", "khanh@example.com", "0967000007",
                Collections.singletonList(new OrderItem("SD-64", "SD card", 150_000, 2, 20)), normalDay)
                .promo("WELCOME").ship("J&T", "INNER_CITY").pay("COD").notifyBy("EMAIL"));

        // 8. Unknown promo code + GHTK 3.2 kg + COD + SMS with an invalid phone
        processor.process(new Order("ORD-008", "Lan", null, "12345",
                Collections.singletonList(new OrderItem("LP-05", "Laptop stand", 280_000, 2, 1600)), normalDay)
                .promo("WELCOME").ship("GHTK", "INNER_CITY").pay("COD").notifyBy("SMS"));

        System.out.println("---- Saved orders ----");
        for (Order o : OrderProcessor.findAll()) {
            System.out.println(o.getId() + " subtotal=" + o.getSubtotal() + " discount=" + o.getDiscount()
                    + " shipping=" + o.getShippingFee() + " paymentFee=" + o.getPaymentFee()
                    + " total=" + o.getTotal() + " status=" + o.getStatus() + " tx=" + o.getTransactionId());
        }
        System.out.println("momo-0901 balance=" + OrderProcessor.walletBalance("momo-0901"));
        System.out.println("momo-0902 balance=" + OrderProcessor.walletBalance("momo-0902"));
    }
}
