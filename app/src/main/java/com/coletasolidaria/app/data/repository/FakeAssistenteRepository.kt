package com.coletasolidaria.app.data.repository

import android.graphics.Bitmap
import com.coletasolidaria.app.domain.repository.AssistenteRepository
import kotlinx.coroutines.delay

// Versão de teste: responde texto fixo. Será trocada pela versão com Gemini (RF16).
class FakeAssistenteRepository : AssistenteRepository {

    override suspend fun enviarMensagem(texto: String, imagem: Bitmap?): String {
        delay(NETWORK_LATENCY_MS)
        return if (imagem != null) {
            "Resposta de teste para a foto enviada. $texto".trim()
        } else {
            "Resposta de teste. Você perguntou: $texto"
        }
    }

    private companion object {
        const val NETWORK_LATENCY_MS = 1000L
    }
}
