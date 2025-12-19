package ir.omid.wallet.service;

import ir.omid.wallet.common.EventPublisher;
import ir.omid.wallet.dto.UserPatchDTO;
import ir.omid.wallet.dto.UserQueryDTO;
import ir.omid.wallet.dto.events.UserCreatedEvent;
import ir.omid.wallet.dto.events.UserProfileUpdatedEvent;
import ir.omid.wallet.entity.User;
import ir.omid.wallet.exception.UserNotFoundException;
import ir.omid.wallet.repo.UserRepository;
import ir.omid.wallet.service.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final EventPublisher eventPublisher;
    private final TokenRevokeService tokenRevokeService;

    public UserService(UserRepository userRepository, EventPublisher eventPublisher, TokenRevokeService tokenRevokeService) {
        this.userRepository = userRepository;
        this.eventPublisher = eventPublisher;
        this.tokenRevokeService = tokenRevokeService;
    }

    public UserQueryDTO getOrCreate(String keycloakId) {
        Optional<User> fetched = userRepository.findByKeycloakId(keycloakId);
        if (fetched.isPresent()) {
            return UserMapper.toQueryDTO(fetched.get());
        }
        User user = new User();
        user.setKeycloakId(keycloakId);
        User saved = userRepository.save(user);
        eventPublisher.publish(new UserCreatedEvent(saved));
        return UserMapper.toQueryDTO(saved);
    }

    public User findByKeycloakId(String keycloakId) {
        return userRepository.findByKeycloakId(keycloakId).orElse(null);
    }

    public User save(User user) {
        return userRepository.save(user);
    }
    public UserQueryDTO update(UserPatchDTO userPatchDTO, String keycloakId) {
        User user = userRepository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new UserNotFoundException(keycloakId));

        UserMapper.applyPatch(userPatchDTO, user);
        User saved = userRepository.save(user);
        eventPublisher.publish(new UserProfileUpdatedEvent(user, saved));
        return UserMapper.toQueryDTO(saved);
    }

    public void logout(String jti, Instant expiresAt) {
        tokenRevokeService.revoke(jti, expiresAt);
    }
}
