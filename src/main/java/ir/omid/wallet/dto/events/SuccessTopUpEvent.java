package ir.omid.wallet.dto.events;

import java.math.BigDecimal;
import java.util.UUID;

public record SuccessTopUpEvent(UUID walletId, BigDecimal amount) {
}
