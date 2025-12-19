package ir.omid.wallet.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "TRANASACTION_TOP_UP")
public class WalletTopUp extends Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "TOP_UP_SEQ")
    private Long id;
    @ManyToOne
    @JoinColumn(name = "WALLET", nullable = false, updatable = false)
    private Wallet wallet;

    public WalletTopUp() {
    }

    public WalletTopUp(Wallet wallet, BigDecimal amount) {
        this.wallet = wallet;
        this.setAmount(amount);
    }

    public Wallet getWallet() {
        return wallet;
    }

    public void setWallet(Wallet wallet) {
        this.wallet = wallet;
    }
}
