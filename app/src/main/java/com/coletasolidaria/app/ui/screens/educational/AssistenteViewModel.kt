package com.coletasolidaria.app.ui.screens.educational

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coletasolidaria.app.data.repository.GeminiAssistenteRepository
import com.coletasolidaria.app.domain.model.MensagemChat
import com.coletasolidaria.app.domain.repository.AssistenteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AssistenteViewModel(
    private val repository: AssistenteRepository = GeminiAssistenteRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AssistenteUiState())
    val uiState: StateFlow<AssistenteUiState> = _uiState.asStateFlow()

    fun enviar(texto: String, imagem: Bitmap? = null) {
        if (texto.isBlank() && imagem == null) return
        if (_uiState.value.carregando) return

        val mensagemUsuario = MensagemChat(
            texto = texto,
            enviadaPeloUsuario = true,
            imagem = imagem
        )
        _uiState.update {
            it.copy(
                mensagens = it.mensagens + mensagemUsuario,
                carregando = true,
                erro = null
            )
        }

        viewModelScope.launch {
            try {
                val resposta = repository.enviarMensagem(texto, imagem)
                _uiState.update {
                    it.copy(
                        mensagens = it.mensagens + MensagemChat(
                            texto = resposta,
                            enviadaPeloUsuario = false
                        ),
                        carregando = false
                    )
                }
            } catch (e: Exception) {
                Log.e("Assistente", "Falha ao chamar o Gemini", e)
                _uiState.update {
                    it.copy(
                        carregando = false,
                        erro = "Não foi possível obter a resposta. Tente novamente."
                    )
                }
            }
        }
    }
}
