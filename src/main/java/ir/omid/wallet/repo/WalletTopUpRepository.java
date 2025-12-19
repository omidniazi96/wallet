package ir.omid.wallet.repo;

import ir.omid.wallet.entity.WalletTopUp;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletTopUpRepository extends JpaRepository<WalletTopUp, Long> {
}
