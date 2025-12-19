package ir.omid.wallet.service;

import ir.omid.wallet.dto.UserPatchDTO;
import ir.omid.wallet.dto.UserQueryDTO;
import ir.omid.wallet.entity.User;
import ir.omid.wallet.exception.UserNotFoundException;
import ir.omid.wallet.repo.UserRepository;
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
            return UserMapper.toQueryDTO(fetched.get());
        }
        User user = new User();
        user.setKeycloakId(keycloakId);
        return UserMapper.toQueryDTO(userRepository.save(user));
    }

    public UserQueryDTO update(UserPatchDTO userPatchDTO, String keycloakId) {
        User user = userRepository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new UserNotFoundException(keycloakId));

        UserMapper.applyPatch(userPatchDTO, user);

        return UserMapper.toQueryDTO(userRepository.save(user));
    }
}
