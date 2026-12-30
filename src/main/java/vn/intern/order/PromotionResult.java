package vn.intern.order;

public class PromotionResult {
    private final long discount;
    private final boolean freeShip;

    public PromotionResult(long discount, boolean freeShip) {
        this.discount = discount;
        this.freeShip = freeShip;
    }

    public long getDiscount() {
        return discount;
    }

    public boolean isFreeShip() {
        return freeShip;
    }
}
