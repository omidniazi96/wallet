package ir.omid.wallet.dto.events;

import java.math.BigDecimal;
import java.util.UUID;

public record SuccessTransferEvent(UUID fromWalletId, UUID toWalletId, BigDecimal amount) {
}
