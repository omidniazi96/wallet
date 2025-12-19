package ir.omid.wallet.exception;

import org.springframework.http.HttpStatus;

import java.util.UUID;

public class WalletNotFoundException extends BusinessException {
    public WalletNotFoundException(UUID walletId) {
        super("wallet with id %s did not found".formatted(walletId), HttpStatus.NOT_FOUND);
    }
}
