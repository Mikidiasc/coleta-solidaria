package com.coletasolidaria.app.domain.repository

import android.graphics.Bitmap

interface AssistenteRepository {
    suspend fun enviarMensagem(texto: String, imagem: Bitmap? = null): String
}
