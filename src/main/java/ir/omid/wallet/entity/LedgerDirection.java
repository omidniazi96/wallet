package ir.omid.wallet.entity;

public enum LedgerDirection {
    CREDIT(0), DEBIT(1);

    private final int type;

    LedgerDirection(int type) {
        this.type = type;
    }

    public int getType() {
        return type;
    }
}
