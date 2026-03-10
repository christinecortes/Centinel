package com.example.centinel.data.local.view

import androidx.room.DatabaseView
import java.math.BigDecimal

@DatabaseView(
    viewName = "wallet_details_view",
    value = """
        SELECT
            w.walletId,
            w.userId,
            w.name,
            w.currency,

            -- Initial balance + transaction impact
            CAST(w.initialBalance AS NUMERIC) +
            CAST(COALESCE(SUM(
                CASE
                    -- INCOME adds
                    WHEN t.transactionType = 'INCOME'
                        AND t.walletId = w.walletId
                        THEN t.amount

                    -- EXPENSE subtracts
                    WHEN t.transactionType = 'EXPENSE'
                        AND t.walletId = w.walletId
                        THEN -t.amount

                    -- TRANSFER OUT subtracts + fee
                    WHEN t.transactionType = 'TRANSFER'
                        AND t.walletId = w.walletId
                        THEN -t.amount - COALESCE(t.transferFee, 0)

                    -- TRANSFER IN adds
                    WHEN t.transactionType = 'TRANSFER'
                        AND t.targetWalletId = w.walletId
                        THEN t.amount

                    ELSE 0
                END
            ), 0) AS NUMERIC) AS balance,

            COUNT(t.transactionId) AS transactionCount

        FROM wallets w
        LEFT JOIN transactions t
            ON w.walletId = t.walletId
            OR w.walletId = t.targetWalletId

        GROUP BY w.walletId
    """
)
data class WalletDetailsView(
    val walletId: Long,
    val userId: String,
    val name: String,
    val currency: String,
    val balance: BigDecimal,
    val transactionCount: Int
)