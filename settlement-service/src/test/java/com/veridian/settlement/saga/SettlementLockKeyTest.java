package com.veridian.settlement.saga;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class SettlementLockKeyTest {

    @Test
    void accountPairOrderDoesNotChangeLockKey() {
        assertEquals(
                SettlementLockKey.forAccounts("account-a", "account-b"),
                SettlementLockKey.forAccounts("account-b", "account-a")
        );
    }

    @Test
    void distinctAccountPairsHaveDistinctLockKeys() {
        assertNotEquals(
                SettlementLockKey.forAccounts("account-a", "account-b"),
                SettlementLockKey.forAccounts("account-a:b", "account-c")
        );
    }
}
