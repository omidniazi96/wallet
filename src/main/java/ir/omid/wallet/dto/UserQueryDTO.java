package ir.omid.wallet.dto;

import java.util.UUID;

public record UserQueryDTO(String name, String publicId, UUID walletId) {}
