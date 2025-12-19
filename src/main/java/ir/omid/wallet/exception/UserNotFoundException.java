package ir.omid.wallet.exception;

import org.springframework.http.HttpStatus;

public class UserNotFoundException extends BusinessException {
    public UserNotFoundException(String userId) {
        super("user with id %s not found".formatted(userId), HttpStatus.NOT_FOUND);
    }
}
