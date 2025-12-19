package ir.omid.wallet.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "TRANSFER")
public class WalletTransfer extends Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "TRANSFER_SEQ")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "FROM_WALLET")
    private Wallet fromWallet;

    @ManyToOne
    @JoinColumn(name = "TO_WALLET")
    private Wallet toWallet;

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
