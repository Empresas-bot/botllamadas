package com.creativem.callinterceptorapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import android.widget.Toast.makeText
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    // 1. Preparamos el "lanzador" que gestiona la respuesta del usuario
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val phoneStateGranted = permissions[Manifest.permission.READ_PHONE_STATE] ?: false
        val callLogGranted = permissions[Manifest.permission.READ_CALL_LOG] ?: false

        if (phoneStateGranted && callLogGranted) {
            makeText(this, "¡Permisos concedidos! El sensor está activo 🤖", Toast.LENGTH_LONG).show()
        } else {
            makeText(this, "Se requieren permisos para que el bot funcione.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 2. Enlazamos el botón del XML
        val btnSolicitarPermisos = findViewById<Button>(R.id.btnSolicitarPermisos)

        // 3. Le damos la acción al hacer clic
        btnSolicitarPermisos.setOnClickListener {
            solicitarPermisos()
        }
    }

    private fun solicitarPermisos() {
        // Verificamos qué permisos nos faltan
        val permisosFaltantes = arrayOf(
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_CALL_LOG
        ).filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }.toTypedArray()

        if (permisosFaltantes.isNotEmpty()) {
            // Si falta alguno, mostramos el diálogo del sistema
            requestPermissionLauncher.launch(permisosFaltantes)
        } else {
            // Si ya los tiene todos, avisamos
            makeText(this, "Los permisos ya estaban concedidos ✅", Toast.LENGTH_SHORT).show()
        }
    }
}