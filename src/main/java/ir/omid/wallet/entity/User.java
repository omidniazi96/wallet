package ir.omid.wallet.entity;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_seq")
    private Long id;
    @Column(name = "KEY_CLOCK_ID", unique = true, nullable = false, updatable = false)
    private String keycloakId;
    @Column(name = "NAME", length = 255)
    private String name;

    @OneToOne(orphanRemoval = true)
    @JoinColumn(name = "WALLET_ID", unique = true)
    private Wallet wallet;

    public Long getId() {
        return id;
    }

    public String getKeycloakId() {
        return keycloakId;
    }

    public void setKeycloakId(String keycloakId) {
        this.keycloakId = keycloakId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Wallet getWallet() {
        return wallet;
    }

    public void setWallet(Wallet wallet) {
        this.wallet = wallet;
        wallet.setOwner(this);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        User user = (User) object;
        return Objects.equals(keycloakId, user.keycloakId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(keycloakId);
    }
}
