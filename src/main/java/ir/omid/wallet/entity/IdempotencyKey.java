package ir.omid.wallet.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "IDEMPOTENCY_KEY")
public class IdempotencyKey {
    @Id
    @Column(name = "IDEMPOTENCY_KEY", nullable = false, updatable = false)
    private String key;

    @Column(name = "TRANSACTION_CODE", updatable = false)
    private UUID transactionCode;

    public IdempotencyKey() {
    }

    public IdempotencyKey(String key, UUID transactionCode) {
        this.key = key;
        this.transactionCode = transactionCode;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public UUID getTransactionCode() {
        return transactionCode;
    }

    public void setTransactionCode(UUID transactionCode) {
        this.transactionCode = transactionCode;
    }
}
