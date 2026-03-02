package com.example.centinel.model.local.view

import androidx.room.DatabaseView
import com.example.centinel.model.TransactionType
import java.math.BigDecimal
import java.time.LocalDateTime

@DatabaseView(
    viewName = "transaction_details_view",
    value = """
        SELECT
            t.transactionId,
            t.userId,
            t.dateTime,
            t.name AS transactionName,
            t.amount,
            t.transactionType,
            t.note,
            t.transferFee,
            t.priceImage,
            t.categoryId,

            w.name AS walletName,
            tw.name AS targetWalletName,
            c.name AS categoryName

        FROM transactions t
        JOIN wallets w
            ON t.walletId = w.walletId
        LEFT JOIN wallets tw
            ON t.targetWalletId = tw.walletId
        LEFT JOIN categories c
            ON t.categoryId = c.categoryId
    """
)
data class TransactionDetailsView(
    val transactionId: Long,
    val userId: String,
    val dateTime: LocalDateTime,
    val transactionName: String,
    val amount: BigDecimal,
    val transactionType: TransactionType,
    val note: String?,
    val transferFee: BigDecimal?,
    val priceImage: String?,
    val categoryId: Long?,
    val walletName: String,
    val targetWalletName: String?,
    val categoryName: String?
)