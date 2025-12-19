package ir.omid.wallet.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import org.springframework.data.annotation.CreatedDate;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@MappedSuperclass
public class Transaction {
    @Column(name = "AMOUNT")
    private BigDecimal amount;
    @CreatedDate
    @Column(name = "TRANSFER_TIME", nullable = false, updatable = false)
    private LocalDateTime transferTime;

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getTransferTime() {
        return transferTime;
    }

    public void setTransferTime(LocalDateTime transferTime) {
        this.transferTime = transferTime;
    }
}
