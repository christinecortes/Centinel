package com.example.centinel.data.remote.mapper

import com.example.centinel.data.Theme
import com.example.centinel.data.local.entity.UserPreference
import com.example.centinel.data.remote.dto.UserPreferenceRemoteDto

object UserPreferenceRemoteMapper {

    fun UserPreference.toDto(): UserPreferenceRemoteDto {
        return UserPreferenceRemoteDto(
            userId = userId,
            theme = theme.name,
            defaultWalletId = defaultWalletId?.toString(),
            currency = currency,
            nickname = nickname
        )
    }

    fun UserPreferenceRemoteDto.toEntity(): UserPreference {
        return UserPreference(
            userId = userId,
            theme = Theme.valueOf(theme),
            defaultWalletId = defaultWalletId?.toLong(),
            currency = currency,
            nickname = nickname
        )
    }
}