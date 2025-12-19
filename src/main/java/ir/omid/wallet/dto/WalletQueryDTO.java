package ir.omid.wallet.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record WalletQueryDTO(UUID publicId, String name, BigDecimal balance, String owner) { }
