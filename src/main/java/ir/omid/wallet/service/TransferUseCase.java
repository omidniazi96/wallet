package ir.omid.wallet.service;

import ir.omid.wallet.common.EventPublisher;
import ir.omid.wallet.dto.TransactionResponseDTO;
import ir.omid.wallet.dto.TransferRequestDTO;
import ir.omid.wallet.dto.events.SuccessTransferEvent;
import ir.omid.wallet.entity.*;
import ir.omid.wallet.exception.SameWalletTransferException;
import ir.omid.wallet.exception.WalletNotFoundException;
import ir.omid.wallet.repo.WalletLedgerRepository;
import ir.omid.wallet.repo.WalletRepository;
import ir.omid.wallet.repo.WalletTransferRepository;
import org.mockito.internal.matchers.Same;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class TransferUseCase {
    private final WalletLedgerRepository walletLedgerRepository;
    private final WalletTransferRepository walletTransferRepository;
    private final WalletRepository walletRepository;

    private final EventPublisher eventPublisher;

    public TransferUseCase(WalletLedgerRepository walletLedgerRepository, WalletTransferRepository walletTransferRepository, WalletRepository walletRepository, EventPublisher eventPublisher) {
        this.walletLedgerRepository = walletLedgerRepository;
        this.walletTransferRepository = walletTransferRepository;
        this.walletRepository = walletRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public TransactionResponseDTO transfer(TransferRequestDTO requestDTO, User owner) {
        UUID fromWalletId = owner.getWallet().getPublicId();

        if (fromWalletId.equals(requestDTO.toWalletId())) {
            throw new SameWalletTransferException();
        }
        Wallet fromWallet = walletRepository.getByPublicId(fromWalletId).orElseThrow(() -> new WalletNotFoundException(fromWalletId));
        Wallet toWallet = walletRepository.getByPublicId(requestDTO.toWalletId()).orElseThrow(() -> new WalletNotFoundException(requestDTO.toWalletId()));
        WalletLedger debitLedger = new WalletLedger(fromWallet, fromWallet.getBalance().subtract(requestDTO.amount()), LedgerDirection.DEBIT);
        WalletLedger creditLedger = new WalletLedger(toWallet, toWallet.getBalance().add(requestDTO.amount()), LedgerDirection.CREDIT);
        WalletTransfer transfer = new WalletTransfer(fromWallet, toWallet, requestDTO.amount());
        fromWallet.deposit(requestDTO.amount());
        toWallet.credit(requestDTO.amount());
        walletLedgerRepository.save(debitLedger);
        walletLedgerRepository.save(creditLedger);
        walletTransferRepository.save(transfer);
        eventPublisher.publish(new SuccessTransferEvent(fromWalletId, requestDTO.toWalletId(), requestDTO.amount()));
        return new TransactionResponseDTO(transfer.getTransactionCode());
    }

}
