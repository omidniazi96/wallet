package ir.omid.wallet.entity;

import jakarta.persistence.AttributeConverter;

public class LedgerDirectionConverter implements AttributeConverter<LedgerDirection, Integer> {
    @Override
    public Integer convertToDatabaseColumn(LedgerDirection ledgerDirection) {
        return ledgerDirection == null ? null : ledgerDirection.getType();
    }

    @Override
    public LedgerDirection convertToEntityAttribute(Integer dbColumn) {
        return dbColumn == null ? null : LedgerDirection.getByType(dbColumn);
    }
}
