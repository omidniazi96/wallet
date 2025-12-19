package ir.omid.wallet.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "TRANASACTION_TRANSFER")
public class WalletTransfer extends Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "TRANSFER_SEQ")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "FROM_WALLET", nullable = false, updatable = false)
    private Wallet fromWallet;

    @ManyToOne
    @JoinColumn(name = "TO_WALLET", nullable = false, updatable = false)
    private Wallet toWallet;

    public WalletTransfer() {
    }

    public WalletTransfer(Wallet fromWallet, Wallet toWallet, BigDecimal amount) {
        this.fromWallet = fromWallet;
        this.toWallet = toWallet;
        this.setAmount(amount);
    }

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
}
