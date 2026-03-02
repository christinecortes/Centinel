package com.example.centinel.model.local.view

import androidx.room.DatabaseView
import com.example.centinel.model.TransactionType
import java.math.BigDecimal

@DatabaseView(
    viewName = "template_details_view",
    value = """
        SELECT
            t.templateId,
            t.userId,
            t.templateName,
            t.transactionName,
            t.amount,
            t.transactionType,
            t.note,
            t.transferFee,

            w.name AS walletName,
            tw.name AS targetWalletName,
            c.name AS categoryName

        FROM templates t
        JOIN wallets w
            ON t.walletId = w.walletId
        LEFT JOIN wallets tw
            ON t.targetWalletId = tw.walletId
        LEFT JOIN categories c
            ON t.categoryId = c.categoryId
    """
)
data class TemplateDetailsView(
    val templateId: Long,
    val userId: String,
    val templateName: String,
    val transactionName: String,
    val amount: BigDecimal,
    val transactionType: TransactionType,
    val note: String?,
    val transferFee: BigDecimal?,
    val walletName: String,
    val targetWalletName: String?,
    val categoryName: String?
)