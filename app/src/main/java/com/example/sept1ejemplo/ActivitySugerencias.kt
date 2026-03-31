package com.example.sept1ejemplo

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.sept1ejemplo.database.AppDatabase
import com.example.sept1ejemplo.databinding.ActivitySugerenciasBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ActivitySugerencias : AppCompatActivity() {

    private lateinit var binding: ActivitySugerenciasBinding
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySugerenciasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = AppDatabase.getDatabase(this)

        binding.buttonEnviarSugerencia.setOnClickListener {
            enviarSugerencia()
        }

        // Cargar y mostrar el nombre del docente
        lifecycleScope.launch {
            val docente = withContext(Dispatchers.IO) {
                database.registroDao().getDocente()
            }
            docente?.let {
                binding.textViewDocenteName.text = "Docente: ${it.nombreCompleto}"
            }
        }
    }

    private fun enviarSugerencia() {
        val sugerencia = binding.editTextSugerencia.text.toString()
        val docenteName = binding.textViewDocenteName.text.toString()

        if (sugerencia.isBlank()) {
            Toast.makeText(this, "Por favor, escriba una sugerencia.", Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_EMAIL, arrayOf("profedecuerdas@gmail.com"))
            putExtra(Intent.EXTRA_SUBJECT, "Sugerencias sobre apk registros")
            putExtra(Intent.EXTRA_TEXT, "Docente: $docenteName\n\n$sugerencia")
        }

        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        } else {
            Toast.makeText(this, "No se encontró una aplicación de correo", Toast.LENGTH_SHORT).show()
        }
    }
}
