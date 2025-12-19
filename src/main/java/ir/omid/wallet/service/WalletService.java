package ir.omid.wallet.service;

import ir.omid.wallet.dto.WalletCreateDTO;
import ir.omid.wallet.dto.WalletQueryDTO;
import ir.omid.wallet.entity.User;
import ir.omid.wallet.entity.Wallet;
import ir.omid.wallet.exception.WalletDuplicationException;
import ir.omid.wallet.service.mapper.WalletMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WalletService {
    private final UserService userService;
    private final TopUpUseCase topUpUseCase;

    public WalletService(UserService userService, TopUpUseCase topUpUseCase) {
        this.userService = userService;
        this.topUpUseCase = topUpUseCase;
    }

    @Transactional
    public WalletQueryDTO createWallet(WalletCreateDTO walletCreateDTO, User owner, String idempotencyKey) {
        if (owner.getWallet() != null) {
            throw new WalletDuplicationException(owner.getKeycloakId());
        }
        Wallet wallet = WalletMapper.fromCreationRequest(walletCreateDTO);
        wallet.setOwner(owner);
        topUpUseCase.topUp(wallet, walletCreateDTO.initialAmount(), idempotencyKey);
        return WalletMapper.toQueryDTO(wallet);
    }
}
