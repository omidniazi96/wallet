package ir.omid.wallet.service;

import ir.omid.wallet.common.EventPublisher;
import ir.omid.wallet.dto.TopUpRequestDTO;
import ir.omid.wallet.dto.TransactionResponseDTO;
import ir.omid.wallet.dto.events.SuccessTopUpEvent;
import ir.omid.wallet.entity.*;
import ir.omid.wallet.exception.WalletNotFoundException;
import ir.omid.wallet.repo.IdempotencyKeyRepository;
import ir.omid.wallet.repo.WalletLedgerRepository;
import ir.omid.wallet.repo.WalletRepository;
import ir.omid.wallet.repo.WalletTopUpRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class TopUpUseCase {
    private final WalletLedgerRepository walletLedgerRepository;
    private final WalletTopUpRepository walletTopUpRepository;
    private final WalletRepository walletRepository;
    private final IdempotencyKeyRepository idempotencyKeyRepository;

    private final EventPublisher eventPublisher;

    public TopUpUseCase(WalletLedgerRepository walletLedgerRepository, WalletTopUpRepository walletTopUpRepository, WalletRepository walletRepository, IdempotencyKeyRepository idempotencyKeyRepository, EventPublisher eventPublisher) {
        this.walletLedgerRepository = walletLedgerRepository;
        this.walletTopUpRepository = walletTopUpRepository;
        this.walletRepository = walletRepository;
        this.idempotencyKeyRepository = idempotencyKeyRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public TransactionResponseDTO topUp(TopUpRequestDTO requestDTO, User owner, String idempotencyKey) {
        Wallet wallet = Optional.ofNullable(owner.getWallet()).orElseThrow(() -> new WalletNotFoundException(owner.getKeycloakId()));
        return topUp(wallet, requestDTO.amount(), idempotencyKey);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public TransactionResponseDTO topUp(Wallet wallet, BigDecimal amount, String idempotencyKey) {
        Optional<IdempotencyKey> duplicate = idempotencyKeyRepository.findById(wallet.getPublicId().toString().concat(idempotencyKey));
        if (duplicate.isPresent()) {
            return new TransactionResponseDTO(duplicate.get().getTransactionCode());
        }
        WalletLedger walletLedger = new WalletLedger(wallet, wallet.getBalance().add(amount), LedgerDirection.CREDIT);
        WalletTopUp walletTopUp = new WalletTopUp(wallet, amount);
        wallet.setBalance(wallet.getBalance().add(amount));
        walletRepository.save(wallet);
        walletLedgerRepository.save(walletLedger);
        walletTopUpRepository.save(walletTopUp);
        idempotencyKeyRepository.save(new IdempotencyKey(wallet.getPublicId().toString().concat(idempotencyKey), walletTopUp.getTransactionCode()));
        eventPublisher.publish(new SuccessTopUpEvent(wallet.getPublicId(), amount));
        return new TransactionResponseDTO(walletTopUp.getTransactionCode());
    }

}
