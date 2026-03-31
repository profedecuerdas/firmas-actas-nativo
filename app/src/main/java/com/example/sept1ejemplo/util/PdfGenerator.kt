package com.example.sept1ejemplo.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.sept1ejemplo.database.RegistroEntity
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Image
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.io.image.ImageDataFactory
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

object PdfGenerator {

    fun generatePdfFileName(registro: RegistroEntity): String {
        val words = registro.nombresApellidos.split(" ")
        val abbreviation = words.joinToString("_") { word ->
            word.take(3).replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        }
        val dateFormat = SimpleDateFormat("dd-MMM-HH-mm", Locale.getDefault())
        val formattedTimestamp = dateFormat.format(Date(registro.timestamp))
        return "Reg${registro.id}_${abbreviation}_$formattedTimestamp.pdf"
    }

    fun generatePdf(context: Context, registro: RegistroEntity, signatureBitmap: Bitmap, nombreDocente: String): File {
        val fileName = generatePdfFileName(registro)
        val file: File

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Lógica moderna para Android 10+ (Crea la carpeta automáticamente)
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/ObservadorEstudiante")
            }
            
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { outputStream ->
                    PdfWriter(outputStream).use { writer ->
                        PdfDocument(writer).use { pdf ->
                            Document(pdf).use { document ->
                                buildDocument(context, document, registro, signatureBitmap, nombreDocente)
                            }
                        }
                    }
                }
            }
            // Retornamos un File representativo para la UI
            file = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "ObservadorEstudiante/$fileName")
        } else {
            // Lógica antigua (Android 9 o inferior)
            val baseDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val appFolder = File(baseDir, "ObservadorEstudiante")
            if (!appFolder.exists()) {
                appFolder.mkdirs()
            }
            file = File(appFolder, fileName)
            PdfWriter(file).use { writer ->
                PdfDocument(writer).use { pdf ->
                    Document(pdf).use { document ->
                        buildDocument(context, document, registro, signatureBitmap, nombreDocente)
                    }
                }
            }
        }
        return file
    }

    private fun buildDocument(context: Context, document: Document, registro: RegistroEntity, signatureBitmap: Bitmap, nombreDocente: String) {
        val membreteId = context.resources.getIdentifier("membrete_optimizado", "drawable", context.packageName)
        if (membreteId != 0) {
            val membreteBitmap = BitmapFactory.decodeResource(context.resources, membreteId)
            val streamMembrete = ByteArrayOutputStream()
            membreteBitmap.compress(Bitmap.CompressFormat.JPEG, 85, streamMembrete)
            val membreteImage = Image(ImageDataFactory.create(streamMembrete.toByteArray()))
            membreteImage.scaleToFit(500f, 150f)
            document.add(membreteImage)
        }

        document.add(Paragraph("Registro #${registro.id}"))
        document.add(Paragraph("Docente: $nombreDocente"))
        document.add(Paragraph("Asignatura: ${registro.asignatura}"))
        document.add(Paragraph("Nota: ${registro.nota}"))

        val streamFirma = ByteArrayOutputStream()
        signatureBitmap.compress(Bitmap.CompressFormat.JPEG, 85, streamFirma)
        val signatureImage = Image(ImageDataFactory.create(streamFirma.toByteArray()))
        signatureImage.scaleToFit(100f, 100f)
        document.add(signatureImage)

        document.add(Paragraph("Estudiante: ${registro.nombresApellidos}"))
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
        document.add(Paragraph("Fecha y Hora: ${dateFormat.format(Date(registro.timestamp))}"))
    }
}
