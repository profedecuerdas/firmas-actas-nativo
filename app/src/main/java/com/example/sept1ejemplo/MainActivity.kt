package com.example.sept1ejemplo

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class MainActivity : AppCompatActivity() {
    private lateinit var spinnerSesion: Spinner
    private lateinit var spinnerFirmante: Spinner
    private val baseFolderName = "Firmas_Documentos"
    private val listFileName = "firmantes.txt"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        spinnerSesion = findViewById(R.id.spinnerSesion)
        spinnerFirmante = findViewById(R.id.spinnerFirmante)
        val btnFirmar: Button = findViewById(R.id.btnFirmar)
        val btnGenerarPdf: Button = findViewById(R.id.btnGenerarPdf)

        checkPermissionsAndLoadFolders()

        spinnerSesion.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val sesionSeleccionada = parent.getItemAtPosition(position).toString()
                if (!sesionSeleccionada.startsWith("No hay") && !sesionSeleccionada.startsWith("Falta")) {
                    cargarFirmantes(sesionSeleccionada)
                } else {
                    spinnerFirmante.adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_item, listOf("Esperando sesión..."))
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        btnFirmar.setOnClickListener {
            val sesion = spinnerSesion.selectedItem?.toString() ?: ""
            var firmante = spinnerFirmante.selectedItem?.toString() ?: ""

            if (sesion.startsWith("No hay") || firmante.startsWith("Seleccione") || firmante.startsWith("Falta")) {
                Toast.makeText(this, "Selección inválida", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (firmante.startsWith("✅ ")) firmante = firmante.removePrefix("✅ ")

            val intent = Intent(this, FirmaActivity::class.java)
            intent.putExtra("sesion", sesion)
            intent.putExtra("firmante", firmante)
            startActivity(intent)
        }

        btnGenerarPdf.setOnClickListener {
            val sesion = spinnerSesion.selectedItem?.toString() ?: ""
            if (sesion.startsWith("No hay") || sesion.isBlank()) {
                Toast.makeText(this, "Seleccione una sesión válida", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // --- VERIFICACIÓN DE PERMISO TERMUX ---
            if (checkSelfPermission("com.termux.permission.RUN_COMMAND") != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf("com.termux.permission.RUN_COMMAND"), 1001)
                Toast.makeText(this, "Concede el permiso de Termux y vuelve a presionar el botón", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            try {
                val intent = Intent()
                intent.setClassName("com.termux", "com.termux.app.RunCommandService")
                intent.action = "com.termux.RUN_COMMAND"
                intent.putExtra("com.termux.RUN_COMMAND_PATH", "/data/data/com.termux/files/home/.termux/tasker/generar_acta.sh")
                intent.putExtra("com.termux.RUN_COMMAND_ARGUMENTS", arrayOf(sesion))
                intent.putExtra("com.termux.RUN_COMMAND_BACKGROUND", true)
                intent.putExtra("com.termux.RUN_COMMAND_SESSION_ACTION", "0")

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(intent)
                } else {
                    startService(intent)
                }
                Toast.makeText(this, "Orden enviada a Termux en segundo plano.", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Error de sistema: ${e.message}", Toast.LENGTH_LONG).show()
                Log.e("TermuxIntent", "Error al conectar con Termux", e)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        checkPermissionsAndLoadFolders()
    }

    private fun checkPermissionsAndLoadFolders() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !Environment.isExternalStorageManager()) {
            try {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                intent.data = Uri.fromParts("package", packageName, null)
                startActivity(intent)
            } catch (e: Exception) {
                startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
            }
            return
        }
        cargarSesiones()
    }

    private fun cargarSesiones() {
        val baseDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), baseFolderName)
        if (!baseDir.exists()) baseDir.mkdirs()

        val carpetas = baseDir.listFiles { file -> file.isDirectory }?.map { it.name } ?: emptyList()
        val listado = if (carpetas.isEmpty()) listOf("No hay carpetas en $baseFolderName") else carpetas
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, listado)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerSesion.adapter = adapter
    }

    private fun cargarFirmantes(sesion: String) {
        val firmantes = mutableListOf("Seleccione al firmante...")
        val sessionDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "$baseFolderName/$sesion")
        val file = File(sessionDir, listFileName)

        if (file.exists()) {
            file.forEachLine { line -> 
                if (line.isNotBlank()) {
                    val nombreLimpio = line.trim()
                    val pngFile = File(sessionDir, "${nombreLimpio.replace(" ", "_")}.png")
                    if (pngFile.exists()) firmantes.add("✅ $nombreLimpio") else firmantes.add(nombreLimpio)
                }
            }
        } else {
            firmantes.add("Falta crear $listFileName aquí")
        }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, firmantes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFirmante.adapter = adapter
    }
}
