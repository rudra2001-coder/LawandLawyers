package com.rudra.lawandlawyers

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

class DocumentManager(private val context: Context) {

    private val documentsDir: File
        get() = File(context.filesDir, "documents").also { it.mkdirs() }

    fun copyToInternalStorage(uri: Uri, fileName: String, mimeType: String): File? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val targetFile = File(documentsDir, "${System.currentTimeMillis()}_$fileName")
            FileOutputStream(targetFile).use { output ->
                inputStream.copyTo(output)
            }
            inputStream.close()
            targetFile
        } catch (e: Exception) {
            null
        }
    }

    fun getFileForDocument(filePath: String): File? {
        val file = File(filePath)
        return if (file.exists()) file else null
    }

    fun deleteDocumentFile(filePath: String): Boolean {
        return File(filePath).delete()
    }

    fun getDocumentsDirSize(): Long {
        return documentsDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    companion object {
        fun getMimeType(fileName: String): String {
            return when {
                fileName.endsWith(".jpg") || fileName.endsWith(".jpeg") -> "image/jpeg"
                fileName.endsWith(".png") -> "image/png"
                fileName.endsWith(".gif") -> "image/gif"
                fileName.endsWith(".pdf") -> "application/pdf"
                fileName.endsWith(".doc") -> "application/msword"
                fileName.endsWith(".docx") -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                fileName.endsWith(".txt") -> "text/plain"
                else -> "*/*"
            }
        }
    }
}
