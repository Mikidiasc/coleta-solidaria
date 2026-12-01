package com.coletasolidaria.app.ui.screens.resident.learn

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.coletasolidaria.app.ui.components.ColetaSolidariaTopBar

/**
 * Tela "Aprender" do morador — em branco de propósito.
 * O conteúdo educativo está a cargo de outra pessoa da equipe: basta preencher o Box abaixo.
 */
@Composable
fun ResidentLearnScreen(
    bottomBar: @Composable () -> Unit
) {
    Scaffold(
        topBar = { ColetaSolidariaTopBar(title = "Aprender") },
        bottomBar = bottomBar,
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // TODO: conteúdo educativo sobre separação de materiais.
        }
    }
}
