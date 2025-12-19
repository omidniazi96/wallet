package ir.omid.wallet.exception;

import org.springframework.http.HttpStatus;

public class SameWalletTransferException extends BusinessException {
    public SameWalletTransferException() {
        super("Source and destination wallets cannot be the same", HttpStatus.BAD_REQUEST);
    }
}
