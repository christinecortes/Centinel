package com.example.centinel.model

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
    NONE,
    DAILY,
    WEEKLY,
    MONTHLY,
    QUARTERLY,
    YEARLY
}

enum class TrendPeriod {
    WEEKLY,
    MONTHLY,
    YEARLY
}