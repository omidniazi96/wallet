package ir.omid.wallet.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.UUID;

@Entity
@Table(name = "WALLET")
public class Wallet {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "wallet_seq_gen")
    private Long id;

    @Column(name = "PUBLIC_ID", nullable = false, updatable = false, unique = true)
    private UUID publicId;
    @Column(name = "NAME", nullable = false)
    private String name;

    @Column(name = "BALANCE", nullable = false)
    private BigDecimal balance;

    @OneToOne
    @JoinColumn(name = "OWNER_ID")
    private User owner;

    @Version
    private Timestamp version;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public UUID getPublicId() {
        return publicId;
    }

    public void setPublicId(UUID publicId) {
        this.publicId = publicId;
    }

    public BigDecimal getBalance() {
        return balance == null ? new BigDecimal(0) : balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public void deposit(BigDecimal balance) {
        this.balance = this.balance.subtract(balance);
    }

    public void credit(BigDecimal balance) {
        this.balance = this.balance.add(balance);
    }
    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
        owner.setWallet(this);
    }
}
