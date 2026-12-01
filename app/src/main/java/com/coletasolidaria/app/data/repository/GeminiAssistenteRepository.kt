package com.coletasolidaria.app.data.repository

import android.graphics.Bitmap
import com.coletasolidaria.app.domain.repository.AssistenteRepository
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content

class GeminiAssistenteRepository : AssistenteRepository {

    private val model = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel(
            modelName = MODEL_NAME,
            systemInstruction = content {
                text(
                    "Você é um assistente de reciclagem do app Coleta Solidária, em Fortaleza. " +
                            "Responda sempre em português, de forma curta. Ao receber uma pergunta ou foto, " +
                            "diga qual é o material, se é reciclável e como separar e descartar corretamente. " +
                            "Se o assunto não for reciclagem, diga que só pode ajudar com isso."
                )
            }
        )

    private val chat = model.startChat()

    override suspend fun enviarMensagem(texto: String, imagem: Bitmap?): String {
        val resposta = chat.sendMessage(
            content {
                if (imagem != null) image(imagem)
                if (texto.isNotBlank()) text(texto)
            }
        )
        return resposta.text ?: "Não consegui gerar uma resposta."
    }

    private companion object {
        const val MODEL_NAME = "gemini-3.5-flash"
    }
}