package ir.omid.wallet.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "TRANSFER")
public class WalletTransfer {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "TRANSFER_SEQ")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "FROM_WALLET")
    private Wallet fromWallet;

    @ManyToOne
    @JoinColumn(name = "TO_WALLET")
    private Wallet toWallet;

    @Column(name = "AMOUNT")
    private BigDecimal amount;

    @CreatedDate
    @Column(name = "TRANSFER_TIME", nullable = false, updatable = false)
    private LocalDateTime transferTime;

    public Wallet getFromWallet() {
        return fromWallet;
    }

    public void setFromWallet(Wallet fromWallet) {
        this.fromWallet = fromWallet;
    }

    public Wallet getToWallet() {
        return toWallet;
    }

    public void setToWallet(Wallet toWallet) {
        this.toWallet = toWallet;
    }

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
