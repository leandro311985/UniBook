package com.leandro.unibook.home.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leandro.unibook.attendance.domain.usecase.GetAttendancesUseCase
import com.leandro.unibook.home.data.ChurchSettingsRepository
import com.leandro.unibook.home.data.UserProfileRepository
import com.leandro.unibook.home.data.remote.UserApiService
import com.leandro.unibook.home.data.remote.dto.IncomingShareDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getAttendances: GetAttendancesUseCase,
    private val churchSettingsRepository: ChurchSettingsRepository? = null,
    private val userProfileRepository: UserProfileRepository? = null,
    private val userApiService: UserApiService? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    var churchName by mutableStateOf(churchSettingsRepository?.getChurchName() ?: "Igreja Central - Sede")
        private set

    var churchPhotoBase64 by mutableStateOf(churchSettingsRepository?.getChurchPhoto() ?: "")
        private set
    var userNickname by mutableStateOf(userProfileRepository?.getNickname().orEmpty())
        private set
    var userPhone by mutableStateOf(userProfileRepository?.getPhone().orEmpty())
        private set
    var userMinistry by mutableStateOf(userProfileRepository?.getMinistry().orEmpty())
        private set

    var incomingShares by mutableStateOf<List<IncomingShareDto>>(emptyList())
        private set

    init {
        observeAttendances()
        loadAttendances()
        syncUserDataIfNeeded()
        loadIncomingShares()
    }

    fun updateChurchProfile(name: String, photoBase64: String) {
        churchSettingsRepository?.saveChurchName(name)
        churchSettingsRepository?.saveChurchPhoto(photoBase64)
        churchName = name
        churchPhotoBase64 = photoBase64
    }

    fun updateUserProfile(nickname: String, phone: String, ministry: String) {
        userProfileRepository?.saveProfile(nickname, phone, ministry)
        userNickname = nickname
        userPhone = phone
        userMinistry = ministry

        syncUserData(nickname, phone)
    }

    private fun syncUserData(nickname: String, phone: String) {
        if (nickname.isBlank() && phone.isBlank()) return
        viewModelScope.launch {
            try {
                userApiService?.saveUserData(nickname = nickname, telefone = phone)
            } catch (e: Exception) {
                println("Erro ao sincronizar dados do usuário: ${e.message}")
            }
        }
    }

    private fun syncUserDataIfNeeded() {
        if (userNickname.isNotBlank() || userPhone.isNotBlank()) {
            syncUserData(userNickname, userPhone)
        }
    }

    fun loadIncomingShares() {
        viewModelScope.launch {
            try {
                incomingShares = userApiService?.getIncomingShares() ?: emptyList()
            } catch (e: Exception) {
                println("Erro ao carregar solicitações recebidas: ${e.message}")
            }
        }
    }

    fun shareContacts(telefoneDestino: String, atendimentoIds: List<String>, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                userApiService?.shareContacts(telefoneDestino, atendimentoIds)
                onResult(true, null)
            } catch (e: Exception) {
                val message = when {
                    e.message?.contains("404") == true -> "Telefone destino não cadastrado no app."
                    e.message?.contains("400") == true -> "Telefone inválido."
                    e.message?.contains("409") == true -> "Conflito: número já em uso."
                    else -> "Erro ao compartilhar contatos: ${e.message}"
                }
                onResult(false, message)
            }
        }
    }

    fun acceptShare(id: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                userApiService?.acceptShare(id)
                loadIncomingShares()
                loadAttendances(forceFetch = true)
                onResult(true, null)
            } catch (e: Exception) {
                onResult(false, "Erro ao aceitar solicitação: ${e.message}")
            }
        }
    }

    fun declineShare(id: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                userApiService?.declineShare(id)
                loadIncomingShares()
                onResult(true, null)
            } catch (e: Exception) {
                onResult(false, "Erro ao recusar solicitação: ${e.message}")
            }
        }
    }

    private fun observeAttendances() {
        viewModelScope.launch {
            getAttendances.observe()
                .catch { e -> _uiState.value = HomeUiState.Error(e.message ?: "Erro ao carregar dados locais.") }
                .collect { list ->
                    _uiState.value = HomeUiState.Success(list)
                }
        }
    }

    fun loadAttendances(forceLift: Boolean = false, forceFetch: Boolean = false) {
        viewModelScope.launch {
            try {
                getAttendances(forceFetch)
            } catch (e: Exception) {
                // Erro de rede tratado graciosamente exibindo dados locais salvos
            }
        }
    }
}
