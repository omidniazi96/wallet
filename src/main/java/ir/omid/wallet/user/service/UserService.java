package ir.omid.wallet.user.service;

import ir.omid.wallet.user.UserQueryDTO;
import ir.omid.wallet.user.entity.User;
import ir.omid.wallet.user.repo.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserQueryDTO getOrCreate(String keycloakId) {
        Optional<User> fetched = userRepository.findByKeycloakId(keycloakId);
        if (fetched.isPresent()) {
            return new UserQueryDTO(fetched.get().getName());
        }
        User user = new User();
        user.setKeycloakId(keycloakId);
        return new UserQueryDTO(userRepository.save(user).getName());
    }
}
