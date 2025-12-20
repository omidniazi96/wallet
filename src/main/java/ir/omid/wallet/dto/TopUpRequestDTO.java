package ir.omid.wallet.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;
public record TopUpRequestDTO(@Positive(message = "{transfer.amount.must.be.positive}") @NotNull(message = "transfer.amount.must.be.not.null") BigDecimal amount) {}
