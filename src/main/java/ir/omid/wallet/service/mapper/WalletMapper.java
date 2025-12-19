package ir.omid.wallet.service.mapper;

import ir.omid.wallet.dto.WalletCreateDTO;
import ir.omid.wallet.dto.WalletQueryDTO;
import ir.omid.wallet.entity.Wallet;

import java.util.UUID;

public class WalletMapper {
    public static Wallet fromCreationRequest(WalletCreateDTO walletCreateDTO) {
        Wallet wallet = new Wallet();
        wallet.setName(walletCreateDTO.name());
        wallet.setBalance(walletCreateDTO.initialAmount());
        wallet.setPublicId(UUID.randomUUID());
        return wallet;
    }

    public static WalletQueryDTO fromCreationRequest(Wallet wallet) {
        return new WalletQueryDTO(wallet.getPublicId(), wallet.getName(), wallet.getBalance(), wallet.getOwner().getKeycloakId());
    }
}
