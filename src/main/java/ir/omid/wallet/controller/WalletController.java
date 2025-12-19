package ir.omid.wallet.controller;

import ir.omid.wallet.common.CurrentUser;
import ir.omid.wallet.dto.WalletCreateDTO;
import ir.omid.wallet.entity.User;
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

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping
    public ResponseEntity<?> createWallet(@RequestBody @Valid WalletCreateDTO walletCreateDTO, @CurrentUser User owner) {
        return ResponseEntity.ok(walletService.createWallet(walletCreateDTO, owner));
    }
}
