package ir.omid.wallet.service;

import ir.omid.wallet.common.EventPublisher;
import ir.omid.wallet.dto.TransactionResponseDTO;
import ir.omid.wallet.dto.TransferRequestDTO;
import ir.omid.wallet.dto.events.SuccessTransferEvent;
import ir.omid.wallet.entity.*;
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
    private final TransferRules transferRules;

    public TransferUseCase(WalletLedgerRepository walletLedgerRepository, WalletTransferRepository walletTransferRepository, WalletRepository walletRepository, EventPublisher eventPublisher, IdempotencyKeyRepository idempotencyKeyRepository, TransferRules transferRules) {
        this.walletLedgerRepository = walletLedgerRepository;
        this.walletTransferRepository = walletTransferRepository;
        this.walletRepository = walletRepository;
        this.eventPublisher = eventPublisher;
        this.idempotencyKeyRepository = idempotencyKeyRepository;
        this.transferRules = transferRules;
    }

    @Transactional
    public TransactionResponseDTO transfer(TransferRequestDTO requestDTO, User owner, String idempotencyKey) {
        Optional<IdempotencyKey> duplicate = idempotencyKeyRepository.findById(requestDTO.toWalletId().toString().concat(idempotencyKey));
        if (duplicate.isPresent()) {
            return new TransactionResponseDTO(duplicate.get().getTransactionCode());
        }
        UUID fromWalletId = owner.getWallet().getPublicId();

        Optional<Wallet> optionalFrom = walletRepository.getByPublicId(fromWalletId);
        Optional<Wallet> optionalTo = walletRepository.getByPublicId(requestDTO.toWalletId());

        transferRules.check(optionalFrom, optionalTo, fromWalletId, requestDTO.toWalletId(), requestDTO.amount());

        Wallet fromWallet = optionalFrom.get();
        Wallet toWallet = optionalTo.get();
        WalletLedger debitLedger = new WalletLedger(fromWallet, fromWallet.getBalance().subtract(requestDTO.amount()), LedgerDirection.DEBIT);
        WalletLedger creditLedger = new WalletLedger(toWallet, toWallet.getBalance().add(requestDTO.amount()), LedgerDirection.CREDIT);
        WalletTransfer transfer = new WalletTransfer(fromWallet, toWallet, requestDTO.amount());
        fromWallet.deposit(requestDTO.amount());
        toWallet.credit(requestDTO.amount());
        walletLedgerRepository.save(debitLedger);
        walletLedgerRepository.save(creditLedger);
        walletTransferRepository.save(transfer);
        idempotencyKeyRepository.save(new IdempotencyKey(requestDTO.toWalletId().toString().concat(idempotencyKey), transfer.getTransactionCode()));
        eventPublisher.publish(new SuccessTransferEvent(fromWalletId, requestDTO.toWalletId(), requestDTO.amount()));
        return new TransactionResponseDTO(transfer.getTransactionCode());
    }

}
