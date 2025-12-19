package ir.omid.wallet.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "WALLET_LEDGER")
@EntityListeners(AuditingEntityListener.class)
public class WalletLedger {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "WALLET_LEDGER_SEQ")
    private Long id;
    @ManyToOne
    @JoinColumn(name = "WALLET_ID", nullable = false, updatable = false)
    private Wallet wallet;
    @Column(name = "BALANCE_AFTER", nullable = false, updatable = false)
    private BigDecimal balanceAfter;
    @Column(name = "LEDGER_DIRECTION", updatable = false, nullable = false)
    @Convert(converter = LedgerDirectionConverter.class)
    private LedgerDirection ledgerDirection;
    @CreatedDate
    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public WalletLedger() {
    }

    public WalletLedger(Wallet wallet, BigDecimal balanceAfter, LedgerDirection ledgerDirection) {
        this.wallet = wallet;
        this.balanceAfter = balanceAfter;
        this.ledgerDirection = ledgerDirection;
    }

    public Wallet getWallet() {
        return wallet;
    }

    public void setWallet(Wallet wallet) {
        this.wallet = wallet;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public void setBalanceAfter(BigDecimal balanceAfter) {
        this.balanceAfter = balanceAfter;
    }

    public LedgerDirection getLedgerDirection() {
        return ledgerDirection;
    }

    public void setLedgerDirection(LedgerDirection ledgerDirection) {
        this.ledgerDirection = ledgerDirection;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
