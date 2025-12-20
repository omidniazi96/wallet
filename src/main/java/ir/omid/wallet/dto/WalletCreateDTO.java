package ir.omid.wallet.dto;

import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record WalletCreateDTO(@Size(min = 3, max = 255, message = "{wallet.name.length.error}") String name,
                              @PositiveOrZero(message = "{wallet.amount.must.be.positive.or.zero}") BigDecimal initialAmount,
                              String idempotencyKey) {

}
