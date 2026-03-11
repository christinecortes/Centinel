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
            
            printf('%.2f',
                ROUND(
                    -- Initial balance + transaction impact
                    CAST(w.initialBalance AS NUMERIC) +
                    COALESCE(SUM(
                        CASE
                            -- INCOME adds
                            WHEN t.transactionType = 'INCOME'
                                AND t.walletId = w.walletId
                                THEN CAST(t.amount AS NUMERIC)

                            -- EXPENSE subtracts
                            WHEN t.transactionType = 'EXPENSE'
                                AND t.walletId = w.walletId
                                THEN -CAST(t.amount AS NUMERIC)

                            -- TRANSFER OUT subtracts + fee
                            WHEN t.transactionType = 'TRANSFER'
                                AND t.walletId = w.walletId
                                THEN -CAST(t.amount AS NUMERIC) - COALESCE(CAST(t.transferFee AS NUMERIC),0)

                            WHEN t.transactionType = 'TRANSFER'
                                AND t.targetWalletId = w.walletId
                                THEN CAST(t.amount AS NUMERIC)

                            ELSE 0
                        END
                    ),0),
                2)
            ) AS balance,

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