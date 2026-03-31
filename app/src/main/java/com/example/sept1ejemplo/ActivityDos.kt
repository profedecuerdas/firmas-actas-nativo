package com.example.sept1ejemplo

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.sept1ejemplo.database.AppDatabase
import com.example.sept1ejemplo.databinding.ActivityDosBinding
import com.example.sept1ejemplo.util.PdfGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class ActivityDos : AppCompatActivity() {

    private lateinit var binding: ActivityDosBinding
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = AppDatabase.getDatabase(this)

        val nombresApellidos = intent.getStringExtra("NOMBRES_APELLIDOS") ?: ""
        val nota = intent.getStringExtra("NOTA") ?: ""
        val asignatura = intent.getStringExtra("ASIGNATURA") ?: ""
        val timestamp = intent.getLongExtra("TIMESTAMP", 0L)
        val registroId = intent.getIntExtra("REGISTRO_ID", -1)
        val signatureSize = intent.getIntExtra("SIGNATURE_SIZE", 0)

        // Generar el nombre del archivo PDF
        val pdfFileName = PdfGenerator.generatePdfFileName(
            com.example.sept1ejemplo.database.RegistroEntity(
                id = registroId,
                nombresApellidos = nombresApellidos,
                nota = nota,
                asignatura = asignatura,
                timestamp = timestamp
            )
        )

        binding.textViewMensaje.text = "Se registró correctamente en la base de datos, " +
                "y se creó el documento $pdfFileName en la carpeta de descargas del dispositivo " +
                "(Registro #$registroId).\n" +
                "Tamaño de la firma: $signatureSize bytes.\n" +
                "Asignatura: $asignatura"

        binding.buttonVolverMain.setOnClickListener { finish() }

        binding.buttonIrTres.setOnClickListener {
            startActivity(Intent(this, ActivityTres::class.java))
        }

        binding.buttonIrSugerencias.setOnClickListener {
            startActivity(Intent(this, ActivitySugerencias::class.java))
        }

        lifecycleScope.launch {
            val docente = withContext(Dispatchers.IO) { database.registroDao().getDocente() }
            docente?.let {
                binding.textViewDocenteName.text = "Docente: ${it.nombreCompleto}"
            }
        }
    }
}
