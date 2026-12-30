package vn.intern.order;

public class ShippingResult {
    private final boolean supported;
    private final long fee;
    private final String error;

    public ShippingResult(boolean supported, long fee, String error) {
        this.supported = supported;
        this.fee = fee;
        this.error = error;
    }

    public boolean isSupported() {
        return supported;
    }

    public long getFee() {
        return fee;
    }

    public String getError() {
        return error;
    }
}
