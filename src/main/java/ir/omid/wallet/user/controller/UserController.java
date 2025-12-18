package ir.omid.wallet.user.controller;

import ir.omid.wallet.user.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
