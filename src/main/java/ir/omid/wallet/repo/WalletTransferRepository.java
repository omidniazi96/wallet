package ir.omid.wallet.repo;

import ir.omid.wallet.entity.WalletTransfer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletTransferRepository extends JpaRepository<WalletTransfer, Long> {
}
