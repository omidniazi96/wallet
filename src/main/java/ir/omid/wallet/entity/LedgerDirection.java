package ir.omid.wallet.entity;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum LedgerDirection {
    CREDIT(0), DEBIT(1);

    private static final Map<Integer, LedgerDirection> BY_TYPE = Arrays.stream(values()).collect(Collectors.toUnmodifiableMap(LedgerDirection::getType, Function.identity()));

    private final int type;

    LedgerDirection(int type) {
        this.type = type;
    }

    public int getType() {
        return type;
    }

    public static LedgerDirection getByType(int type) {
        return BY_TYPE.get(type);
    }

}
