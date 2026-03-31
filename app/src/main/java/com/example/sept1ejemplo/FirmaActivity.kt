package com.example.sept1ejemplo

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.sept1ejemplo.databinding.ActivityFirmaBinding
import java.io.File
import java.io.FileOutputStream

class FirmaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFirmaBinding
    private lateinit var signatureBitmap: Bitmap

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFirmaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val sesion = intent.getStringExtra("sesion") ?: "General"
        val firmante = intent.getStringExtra("firmante") ?: "Desconocido"

        binding.signaturePad.setOnSignedListener(object : com.github.gcacace.signaturepad.views.SignaturePad.OnSignedListener {
            override fun onSigned() {
                binding.btnAceptar.isEnabled = true
                signatureBitmap = binding.signaturePad.signatureBitmap
            }
            override fun onClear() { binding.btnAceptar.isEnabled = false }
            override fun onStartSigning() {}
        })

        binding.btnAceptar.setOnClickListener {
            if (binding.signaturePad.isEmpty) return@setOnClickListener
            
            val resizedSignature = resizeBitmap(signatureBitmap, 600, 300)
            val croppedSignature = cropSignature(resizedSignature)
            guardarFirmaComoPng(croppedSignature, sesion, firmante)
        }

        binding.btnLimpiar.setOnClickListener { binding.signaturePad.clear() }
    }

    private fun resizeBitmap(original: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {
        val aspectRatio = original.width.toFloat() / original.height.toFloat()
        var newWidth = maxWidth
        var newHeight = maxHeight
        if (original.width > original.height) { newHeight = (newWidth / aspectRatio).toInt() } 
        else { newWidth = (newHeight * aspectRatio).toInt() }
        return Bitmap.createScaledBitmap(original, newWidth, newHeight, true)
    }

    private fun cropSignature(bitmap: Bitmap): Bitmap {
        var minX = bitmap.width; var minY = bitmap.height; var maxX = -1; var maxY = -1
        for (x in 0 until bitmap.width) {
            for (y in 0 until bitmap.height) {
                if (bitmap.getPixel(x, y) != Color.WHITE) {
                    if (x < minX) minX = x; if (x > maxX) maxX = x
                    if (y < minY) minY = y; if (y > maxY) maxY = y
                }
            }
        }
        return if (maxX == -1) bitmap else Bitmap.createBitmap(bitmap, minX, minY, maxX - minX + 1, maxY - minY + 1)
    }

    private fun guardarFirmaComoPng(bitmap: Bitmap, sesion: String, firmante: String) {
        val fileName = "${firmante.replace(" ", "_")}.png"
        
        try {
            val baseDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
            val sessionFolder = File(baseDir, "Firmas_Documentos/$sesion")
            if (!sessionFolder.exists()) sessionFolder.mkdirs()
            
            val file = File(sessionFolder, fileName)
            
            // Usar FileOutputStream directo fuerza la sobreescritura del archivo
            FileOutputStream(file).use { out -> 
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) 
            }
            
            Toast.makeText(this, "Firma de $firmante guardada", Toast.LENGTH_SHORT).show()
            finish()
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
