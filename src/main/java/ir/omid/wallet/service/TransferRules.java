package ir.omid.wallet.service;

import ir.omid.wallet.entity.Wallet;
import ir.omid.wallet.exception.InsufficientBalanceException;
import ir.omid.wallet.exception.SameWalletTransferException;
import ir.omid.wallet.exception.WalletNotFoundException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Component
public final class TransferRules {
    private final Rule<TransferContext> rules;

    public TransferRules() {
        rules = sourceAndDestinationWalletMustDiffer()
                .and(fromWalletMustExist())
                .and(toWalletMustExist())
                .and(walletMustHaveEnoughBalance());
    }

    public void check(Optional<Wallet> fromWallet, Optional<Wallet> toWallet, UUID fromWalletId, UUID toWalletId, BigDecimal amount) {
        rules.check(new TransferContext(fromWallet, fromWalletId, toWallet, toWalletId, amount));
    }

    private Rule<TransferContext> sourceAndDestinationWalletMustDiffer() {
        return ctx -> {
            if (ctx.getFromWalletId().equals(ctx.getToWalletId())) throw new SameWalletTransferException();
        };
    }

    private Rule<TransferContext> fromWalletMustExist() {
        return ctx -> {
            if (ctx.getFromWallet().isEmpty()) throw new WalletNotFoundException(ctx.getFromWalletId());
        };
    }

    private Rule<TransferContext> toWalletMustExist() {
        return ctx -> {
            if (ctx.getToWallet().isEmpty()) throw new WalletNotFoundException(ctx.getToWalletId());
        };
    }

    private Rule<TransferContext> walletMustHaveEnoughBalance() {
        return ctx -> {
            if (ctx.getFromWallet().get().getBalance().compareTo(ctx.getAmount()) < 0) {
                throw new InsufficientBalanceException(ctx.getFromWallet().get().getPublicId());
            }
        };
    }

    private static class TransferContext {
        private Optional<Wallet> fromWallet;

        private UUID fromWalletId;
        private Optional<Wallet> toWallet;

        private UUID toWalletId;
        private BigDecimal amount;

        public TransferContext(Optional<Wallet> fromWallet, UUID fromWalletId, Optional<Wallet> toWallet, UUID toWalletId, BigDecimal amount) {
            this.fromWallet = fromWallet;
            this.fromWalletId = fromWalletId;
            this.toWallet = toWallet;
            this.toWalletId = toWalletId;
            this.amount = amount;
        }

        public Optional<Wallet> getFromWallet() {
            return fromWallet;
        }

        public void setFromWallet(Optional<Wallet> fromWallet) {
            this.fromWallet = fromWallet;
        }

        public UUID getFromWalletId() {
            return fromWalletId;
        }

        public void setFromWalletId(UUID fromWalletId) {
            this.fromWalletId = fromWalletId;
        }

        public Optional<Wallet> getToWallet() {
            return toWallet;
        }

        public void setToWallet(Optional<Wallet> toWallet) {
            this.toWallet = toWallet;
        }

        public UUID getToWalletId() {
            return toWalletId;
        }

        public void setToWalletId(UUID toWalletId) {
            this.toWalletId = toWalletId;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
    }
}
