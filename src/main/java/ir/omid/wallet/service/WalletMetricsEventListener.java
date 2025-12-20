package ir.omid.wallet.service;

import io.micrometer.core.instrument.DistributionSummary;
import io.micrometer.core.instrument.MeterRegistry;
import ir.omid.wallet.dto.events.SuccessTopUpEvent;
import ir.omid.wallet.dto.events.SuccessTransferEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class WalletMetricsEventListener {
    private final MeterRegistry registry;

    public WalletMetricsEventListener(MeterRegistry registry) {
        this.registry = registry;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void on(SuccessTransferEvent e) {
        transferCount("success");
        transferAmount().record(e.amount().doubleValue());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void on(SuccessTopUpEvent e) {
        topUpCount("success");
        topUpAmount().record(e.amount().doubleValue());
    }

    private void transferCount(String result) {
        registry.counter("wallet_transfer_total",
                "result", result
        ).increment();
    }

    private DistributionSummary transferAmount() {
        return DistributionSummary.builder("wallet_transfer_amount")
                .register(registry);
    }

    private void topUpCount(String result) {
        registry.counter("wallet_topup_total",
                "result", result
        ).increment();
    }

    private DistributionSummary topUpAmount() {
        return DistributionSummary.builder("wallet_topup_amount")
                .register(registry);
    }
}
