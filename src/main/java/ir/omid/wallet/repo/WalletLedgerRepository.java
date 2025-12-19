package ir.omid.wallet.repo;

import ir.omid.wallet.entity.WalletLedger;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletLedgerRepository extends JpaRepository<WalletLedger, Long> {
}
