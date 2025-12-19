package ir.omid.wallet.exception;

import org.springframework.http.HttpStatus;

import java.util.UUID;

public class InsufficientBalanceException extends BusinessException {
    public InsufficientBalanceException(UUID walletId) {
        super("wallet %s has not sufficient balance to complete transfer".formatted(walletId), HttpStatus.CONFLICT);
    }
}
