package ir.omid.wallet.user.repo;

import ir.omid.wallet.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
