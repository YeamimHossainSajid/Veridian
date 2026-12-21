package com.veridian.settlement.saga;

import com.veridian.settlement.model.SettlementBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
interface SettlementRepository extends JpaRepository<SettlementBatch, Long> {
    Optional<SettlementBatch> findByTradeId(String tradeId);
    List<SettlementBatch> findByStatus(SettlementBatch.SettlementStatus status);
}

@Service
public class SettlementPersistenceService {

    private final SettlementRepository settlementRepository;

    public SettlementPersistenceService(SettlementRepository settlementRepository) {
        this.settlementRepository = settlementRepository;
    }

    @Transactional
    public SettlementBatch save(SettlementBatch batch) {
        return settlementRepository.save(batch);
    }

    @Transactional(readOnly = true)
    public List<SettlementBatch> getAllSettlements() {
        return settlementRepository.findAll();
    }
}
