package com.coletasolidaria.app.ui.screens.educational

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.coletasolidaria.app.domain.model.MensagemChat
import com.coletasolidaria.app.ui.components.ColetaSolidariaTopBar
import com.coletasolidaria.app.ui.theme.ColetaSolidariaDimens

/**
 * Chat com o assistente de reciclagem (RF16). Usado pelos dois perfis:
 * cada um passa a sua própria [bottomBar].
 */
@Composable
fun AssistenteScreen(
    bottomBar: @Composable () -> Unit,
    viewModel: AssistenteViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var texto by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            viewModel.enviar(texto, bitmap)
            texto = ""
        }
    }

    LaunchedEffect(uiState.mensagens.size) {
        if (uiState.mensagens.isNotEmpty()) {
            listState.animateScrollToItem(uiState.mensagens.lastIndex)
        }
    }

    Scaffold(
        topBar = { ColetaSolidariaTopBar(title = "Assistente") },
        bottomBar = bottomBar,
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .padding(ColetaSolidariaDimens.MarginMobile)
        ) {
            Text(
                text = "Pergunte ou envie uma foto de um material. A IA pode errar: confirme com a cooperativa.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = ColetaSolidariaDimens.StackSm)
            )

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(ColetaSolidariaDimens.StackSm)
            ) {
                items(uiState.mensagens, key = { it.id }) { mensagem ->
                    BalaoMensagem(mensagem)
                }
            }

            if (uiState.carregando) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            uiState.erro?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { cameraLauncher.launch(null) }) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = "Enviar foto",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                OutlinedTextField(
                    value = texto,
                    onValueChange = { texto = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Pergunte sobre reciclagem") }
                )
                IconButton(
                    onClick = {
                        viewModel.enviar(texto)
                        texto = ""
                    },
                    enabled = !uiState.carregando
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Enviar",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun BalaoMensagem(mensagem: MensagemChat) {
    val doUsuario = mensagem.enviadaPeloUsuario
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (doUsuario) Arrangement.End else Arrangement.Start
    ) {
        Card(
            modifier = Modifier.widthIn(max = 280.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (doUsuario) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainerHigh
            )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                mensagem.imagem?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = "Foto enviada",
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 180.dp)
                    )
                }
                if (mensagem.texto.isNotBlank()) {
                    Text(text = mensagem.texto, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
