package ir.omid.wallet.service;

import ir.omid.wallet.common.EventPublisher;
import ir.omid.wallet.dto.TransactionResponseDTO;
import ir.omid.wallet.dto.TransferRequestDTO;
import ir.omid.wallet.dto.events.SuccessTransferEvent;
import ir.omid.wallet.entity.*;
import ir.omid.wallet.exception.InsufficientBalanceException;
import ir.omid.wallet.exception.SameWalletTransferException;
import ir.omid.wallet.exception.WalletNotFoundException;
import ir.omid.wallet.repo.IdempotencyKeyRepository;
import ir.omid.wallet.repo.WalletLedgerRepository;
import ir.omid.wallet.repo.WalletRepository;
import ir.omid.wallet.repo.WalletTransferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class TransferUseCase {
    private final WalletLedgerRepository walletLedgerRepository;
    private final WalletTransferRepository walletTransferRepository;
    private final WalletRepository walletRepository;
    private final EventPublisher eventPublisher;
    private final IdempotencyKeyRepository idempotencyKeyRepository;

    public TransferUseCase(WalletLedgerRepository walletLedgerRepository, WalletTransferRepository walletTransferRepository, WalletRepository walletRepository, EventPublisher eventPublisher, IdempotencyKeyRepository idempotencyKeyRepository) {
        this.walletLedgerRepository = walletLedgerRepository;
        this.walletTransferRepository = walletTransferRepository;
        this.walletRepository = walletRepository;
        this.eventPublisher = eventPublisher;
        this.idempotencyKeyRepository = idempotencyKeyRepository;
    }

    @Transactional
    public TransactionResponseDTO transfer(TransferRequestDTO requestDTO, User owner, String idempotencyKey) {
        Optional<IdempotencyKey> duplicate = idempotencyKeyRepository.findById(idempotencyKey);
        if (duplicate.isPresent()) {
            return new TransactionResponseDTO(duplicate.get().getTransactionCode());
        }
        UUID fromWalletId = owner.getWallet().getPublicId();

        if (fromWalletId.equals(requestDTO.toWalletId())) {
            throw new SameWalletTransferException();
        }

        Wallet fromWallet = walletRepository.getByPublicId(fromWalletId).orElseThrow(() -> new WalletNotFoundException(fromWalletId));
        if (fromWallet.getBalance().compareTo(requestDTO.amount()) < 0) {
            throw new InsufficientBalanceException(fromWalletId);
        }
        Wallet toWallet = walletRepository.getByPublicId(requestDTO.toWalletId()).orElseThrow(() -> new WalletNotFoundException(requestDTO.toWalletId()));
        WalletLedger debitLedger = new WalletLedger(fromWallet, fromWallet.getBalance().subtract(requestDTO.amount()), LedgerDirection.DEBIT);
        WalletLedger creditLedger = new WalletLedger(toWallet, toWallet.getBalance().add(requestDTO.amount()), LedgerDirection.CREDIT);
        WalletTransfer transfer = new WalletTransfer(fromWallet, toWallet, requestDTO.amount());
        fromWallet.deposit(requestDTO.amount());
        toWallet.credit(requestDTO.amount());
        walletLedgerRepository.save(debitLedger);
        walletLedgerRepository.save(creditLedger);
        walletTransferRepository.save(transfer);
        idempotencyKeyRepository.save(new IdempotencyKey(idempotencyKey, transfer.getTransactionCode()));
        eventPublisher.publish(new SuccessTransferEvent(fromWalletId, requestDTO.toWalletId(), requestDTO.amount()));
        return new TransactionResponseDTO(transfer.getTransactionCode());
    }

}
