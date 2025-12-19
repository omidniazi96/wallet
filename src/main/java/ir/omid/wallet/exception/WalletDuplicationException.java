package ir.omid.wallet.exception;

import org.springframework.http.HttpStatus;

import java.util.UUID;

public class WalletDuplicationException extends BusinessException {
    public WalletDuplicationException(String userId) {
        super("user with id %s already has a wallet".formatted(userId), HttpStatus.CONFLICT);
    }
}
