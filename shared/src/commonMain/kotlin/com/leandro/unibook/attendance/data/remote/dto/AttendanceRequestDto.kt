package com.leandro.unibook.attendance.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class AttendanceRequestDto(
    val nome: String,
    val endereco: String? = null,
    val bairro: String? = null,
    val telefone: String? = null,
    val email: String? = null,
    val situacaoNaIgreja: List<String> = emptyList(),
    val maiorProblema: String? = null,
    val cultosAFrequentar: String? = null,
    val responsavelAcompanhamento: String? = null,
    val dataAtendimento: String? = null,
    val vistoDoPastor: String? = "Pendente",
    val fotoBase64: String? = null,
    val foto: String? = null,
    val nomeDoGrupo: String? = null
)
