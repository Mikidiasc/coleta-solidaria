package com.coletasolidaria.app.domain.model

import android.graphics.Bitmap

data class MensagemChat(
    val id: Long = System.nanoTime(),
    val texto: String,
    val enviadaPeloUsuario: Boolean,
    val imagem: Bitmap? = null
)
