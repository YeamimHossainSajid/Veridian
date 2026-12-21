package com.veridian.settlement.saga;

final class SettlementLockKey {

    private static final String PREFIX = "settlement:clearing:";

    private SettlementLockKey() {}

    static String forAccounts(String firstAccount, String secondAccount) {
        if (firstAccount == null || secondAccount == null) {
            throw new IllegalArgumentException("Settlement account IDs must not be null");
        }

        boolean firstComesFirst = firstAccount.compareTo(secondAccount) <= 0;
        String lower = firstComesFirst ? firstAccount : secondAccount;
        String higher = firstComesFirst ? secondAccount : firstAccount;
        return PREFIX + lower.length() + ":" + lower + ":" + higher.length() + ":" + higher;
    }
}
