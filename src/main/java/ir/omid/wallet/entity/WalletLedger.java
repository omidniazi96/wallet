package ir.omid.wallet.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "WALLET_LEDGER")
public class WalletLedger {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "WALLET_LEDGER_SEQ")
    private Long id;
    @ManyToOne
    @JoinColumn(name = "WALLET_ID")
    private Wallet wallet;
    @Column(name = "BALANCE_AFTER", nullable = false)
    private BigDecimal balanceAfter;
    @Convert(converter = LedgerDirectionConverter.class)
    private LedgerDirection ledgerDirection;
    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Wallet getWallet() {
        return wallet;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public LedgerDirection getLedgerDirection() {
        return ledgerDirection;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
