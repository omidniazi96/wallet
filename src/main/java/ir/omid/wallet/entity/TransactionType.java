package ir.omid.wallet.entity;

public enum TransactionType {
    TOP_UP(0), TRANSFER(1);

    private final int type;

    TransactionType(int type) {
        this.type = type;
    }

    public int getType() {
        return type;
    }
}
