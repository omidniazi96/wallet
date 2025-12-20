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
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/wallet")
@Validated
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
    public ResponseEntity<?> createWallet(@Valid @NotNull(message = "idempotency.header.is.required") @RequestHeader("Idempotency-Key") String idempotencyKey, @RequestBody @Valid WalletCreateDTO walletCreateDTO, @CurrentUser User owner) {
        return ResponseEntity.ok(walletService.createWallet(walletCreateDTO, owner, idempotencyKey));
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@Valid @NotNull(message = "{idempotency.header.is.required}") @RequestHeader("Idempotency-Key") String idempotencyKey, @RequestBody @Valid TransferRequestDTO transferRequestDTO, @CurrentUser User owner) {
        return ResponseEntity.ok(transferUseCase.transfer(transferRequestDTO, owner, idempotencyKey));
    }

    @PostMapping("/top-up")
    public ResponseEntity<?> topUp(@Valid @NotNull(message = "{idempotency.header.is.required}") @RequestHeader("Idempotency-Key") String idempotencyKey, @RequestBody @Valid TopUpRequestDTO transferRequestDTO, @CurrentUser User owner) {
        return ResponseEntity.ok(topUpUseCase.topUp(transferRequestDTO, owner, idempotencyKey));
    }
}
