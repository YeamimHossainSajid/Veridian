package com.veridian.settlement.saga;

import com.veridian.settlement.model.SettlementBatch;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.UUID;

@Service
public class SettlementSagaCoordinator {

    private final RedissonClient redissonClient;
    private final SettlementPersistenceService settlementPersistenceService;
    private final long lockWaitTimeMs;
    private final long lockLeaseTimeMs;

    public SettlementSagaCoordinator(
            RedissonClient redissonClient,
            SettlementPersistenceService settlementPersistenceService,
            @Value("${veridian.settlement.lock.wait-time-ms:10000}") long lockWaitTimeMs,
            @Value("${veridian.settlement.lock.lease-time-ms:60000}") long lockLeaseTimeMs) {
        if (lockWaitTimeMs < 0 || lockLeaseTimeMs <= 0) {
            throw new IllegalArgumentException("Settlement lock wait must be non-negative and lease must be positive");
        }
        this.redissonClient = redissonClient;
        this.settlementPersistenceService = settlementPersistenceService;
        this.lockWaitTimeMs = lockWaitTimeMs;
        this.lockLeaseTimeMs = lockLeaseTimeMs;
    }

    public SettlementBatch processTradeClearing(String tradeId, String buyer, String seller,
                                               BigDecimal grossAmount, BigDecimal feeAmount) {
        RLock lock = redissonClient.getFairLock(SettlementLockKey.forAccounts(buyer, seller));
        boolean acquired;
        try {
            acquired = lock.tryLock(lockWaitTimeMs, lockLeaseTimeMs, TimeUnit.MILLISECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for settlement clearing lock", exception);
        }

        if (!acquired) {
            throw new IllegalStateException("Timed out waiting for settlement clearing lock");
        }

        try {
            String batchId = "SETTLE-" + UUID.randomUUID();
            SettlementBatch batch = new SettlementBatch(
                    batchId,
                    tradeId,
                    buyer,
                    seller,
                    grossAmount,
                    feeAmount,
                    SettlementBatch.SettlementStatus.COMMITTED
            );
            return settlementPersistenceService.save(batch);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    public List<SettlementBatch> getAllSettlements() {
        return settlementPersistenceService.getAllSettlements();
    }
}
