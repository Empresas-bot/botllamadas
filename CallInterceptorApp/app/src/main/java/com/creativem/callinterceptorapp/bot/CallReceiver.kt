package com.creativem.callinterceptorapp.bot

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.TelephonyManager
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class CallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == TelephonyManager.ACTION_PHONE_STATE_CHANGED) {
            val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE)

            if (state == TelephonyManager.EXTRA_STATE_RINGING) {
                val incomingNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER)

                if (incomingNumber != null) {
                    // Formateamos el número para que BuilderBot lo entienda (ej: 57 + número)
                    val formattedNumber = "57${incomingNumber.replace("+", "").takeLast(10)}"
                    enviarOrdenAlBot(formattedNumber)
                }
            }
        }
    }

    private fun enviarOrdenAlBot(numero: String) {
        val client = OkHttpClient()

        // El JSON que espera tu BuilderBot según tu prueba exitosa
        val json = """
            {
                "number": "$numero",
                "message": "¡Hola! Vimos que intentaste llamarnos. 🤖 Solo atendemos por WhatsApp para darte un mejor servicio."
            }
        """.trimIndent()

        val body = json.toRequestBody("application/json".toMediaType())

        // IMPORTANTE: Aquí usas la IP de tu PC o la URL de Fly.io si ya lo subiste
        val request = Request.Builder()
            .url("http://192.168.1.5:3008/v1/messages")
            .post(body)
            .build()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) Log.d("BotLlamadas", "Orden enviada")
                }
            } catch (e: Exception) {
                Log.e("BotLlamadas", "Error de red: ${e.message}")
            }
        }
    }
}