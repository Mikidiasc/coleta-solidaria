package com.coletasolidaria.app.ui.screens.educational

import com.coletasolidaria.app.domain.model.MensagemChat

data class AssistenteUiState(
    val mensagens: List<MensagemChat> = emptyList(),
    val carregando: Boolean = false,
    val erro: String? = null
)
