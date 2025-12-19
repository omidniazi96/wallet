package ir.omid.wallet.controller;

import ir.omid.wallet.dto.UserPatchDTO;
import ir.omid.wallet.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/self")
    public ResponseEntity<?> getMyProfile(Authentication authentication) {
        return ResponseEntity.ok(userService.getOrCreate(authentication.getName()));
    }

    @PatchMapping
    public ResponseEntity<?> updateProfile(@RequestBody @Valid UserPatchDTO userPatchDTO, Authentication authentication) {
        return ResponseEntity.ok(userService.update(userPatchDTO, authentication.getName()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(JwtAuthenticationToken authentication) {
        userService.logout(authentication.getToken().getId(), authentication.getToken().getExpiresAt());
        return ResponseEntity.noContent().build();
    }
}
