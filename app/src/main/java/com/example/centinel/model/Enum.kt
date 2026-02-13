package com.example.centinel.model

import kotlinx.serialization.Serializable

enum class Status {
    ACTIVE,
    INACTIVE,
    SUSPENDED
}

enum class Theme {
    LIGHT,
    DARK,
    SYSTEM
}

enum class TransactionType {
    INCOME,
    EXPENSE,
    TRANSFER
}

enum class NotificationStatus {
    UNREAD,
    READ,
    ARCHIVED
}

enum class Recurrence {
    ONCE,
    DAILY,
    WEEKLY,
    MONTHLY,
    YEARLY
}

enum class TrendPeriod {
    WEEKLY,
    MONTHLY,
    YEARLY
}

@Serializable
enum class WalletEditOrigin {
    HOME,
    WALLETS
}