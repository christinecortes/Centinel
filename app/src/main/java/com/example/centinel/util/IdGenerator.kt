package com.example.centinel.util

import java.util.UUID

object IdGenerator {

    fun generateLongId(): Long {
        return UUID.randomUUID()
            .mostSignificantBits
            .and(Long.MAX_VALUE)
    }

}