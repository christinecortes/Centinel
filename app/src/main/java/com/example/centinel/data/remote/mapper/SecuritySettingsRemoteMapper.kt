package com.example.centinel.data.remote.mapper

import com.example.centinel.data.local.entity.SecuritySettings
import com.example.centinel.data.remote.dto.SecuritySettingsRemoteDto

object SecuritySettingsRemoteMapper {

    fun SecuritySettings.toDto(): SecuritySettingsRemoteDto {
        return SecuritySettingsRemoteDto(
            userId = userId,
            pinEnabled = pinEnabled,
            pinCode = pinCode,
            biometricEnabled = biometricEnabled
        )
    }

    fun SecuritySettingsRemoteDto.toEntity(): SecuritySettings {
        return SecuritySettings(
            userId = userId,
            pinEnabled = pinEnabled,
            pinCode = pinCode,
            biometricEnabled = biometricEnabled
        )
    }
}