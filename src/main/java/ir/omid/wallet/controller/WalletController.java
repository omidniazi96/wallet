package ir.omid.wallet.controller;

import ir.omid.wallet.common.CurrentUser;
import ir.omid.wallet.dto.TopUpRequestDTO;
import ir.omid.wallet.dto.TransferRequestDTO;
import ir.omid.wallet.dto.WalletCreateDTO;
import ir.omid.wallet.entity.User;
import ir.omid.wallet.service.TopUpUseCase;
import ir.omid.wallet.service.TransferUseCase;
import ir.omid.wallet.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wallet")
public class WalletController {
    private final WalletService walletService;
    private final TransferUseCase transferUseCase;
    private final TopUpUseCase topUpUseCase;

    public WalletController(WalletService walletService, TransferUseCase transferUseCase, TopUpUseCase topUpUseCase) {
        this.walletService = walletService;
        this.transferUseCase = transferUseCase;
        this.topUpUseCase = topUpUseCase;
    }

    @PostMapping
    public ResponseEntity<?> createWallet(@RequestBody @Valid WalletCreateDTO walletCreateDTO, @CurrentUser User owner) {
        return ResponseEntity.ok(walletService.createWallet(walletCreateDTO, owner));
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestBody @Valid TransferRequestDTO transferRequestDTO, @CurrentUser User owner) {
        return ResponseEntity.ok(transferUseCase.transfer(transferRequestDTO, owner));
    }

    @PostMapping("/top-up")
    public ResponseEntity<?> topUp(@RequestBody @Valid TopUpRequestDTO transferRequestDTO, @CurrentUser User owner) {
        return ResponseEntity.ok(topUpUseCase.topUp(transferRequestDTO, owner));
    }
}
