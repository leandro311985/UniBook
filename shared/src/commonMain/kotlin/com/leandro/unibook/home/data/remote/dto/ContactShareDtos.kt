package com.leandro.unibook.home.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ContactShareRequestDto(
    val telefoneDestino: String,
    val atendimentoIds: List<String>
)

@Serializable
data class ContactShareResponseDto(
    val id: String,
    val status: String
)

@Serializable
data class IncomingShareDto(
    val id: String,
    val senderDeviceId: String,
    val contactCount: Int,
    val createdAt: String
)
