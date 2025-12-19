package ir.omid.wallet.dto;

import ir.omid.wallet.entity.Wallet;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public record TransferRequestDTO(@Null UUID fromWalletId, @NotNull(message = "to.wallet.id.must.be.not.null") UUID toWalletId, @Positive(message = "transfer.amount.most.be.positive") BigDecimal amount) {}
