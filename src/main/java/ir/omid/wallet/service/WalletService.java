package ir.omid.wallet.service;

import ir.omid.wallet.dto.WalletCreateDTO;
import ir.omid.wallet.dto.WalletQueryDTO;
import ir.omid.wallet.entity.User;
import ir.omid.wallet.entity.Wallet;
import ir.omid.wallet.exception.WalletDuplicationException;
import ir.omid.wallet.repo.WalletRepository;
import ir.omid.wallet.service.mapper.WalletMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final UserService userService;

    public WalletService(WalletRepository walletRepository, UserService userService) {
        this.walletRepository = walletRepository;
        this.userService = userService;
    }

    @Transactional
    public WalletQueryDTO createWallet(WalletCreateDTO walletCreateDTO, User owner) {
        if (owner.getWallet() != null) {
            throw new WalletDuplicationException(owner.getKeycloakId());
        }
        Wallet wallet = WalletMapper.fromCreationRequest(walletCreateDTO);
        owner.setWallet(wallet);
        Wallet saved = walletRepository.save(wallet);
        userService.save(owner);
        return WalletMapper.toQueryDTO(saved);
    }
}
