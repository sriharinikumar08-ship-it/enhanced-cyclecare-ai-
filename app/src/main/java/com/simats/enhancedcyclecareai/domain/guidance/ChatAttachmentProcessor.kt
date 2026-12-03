package com.simats.enhancedcyclecareai.domain.guidance

import android.content.Context
import android.graphics.pdf.PdfRenderer
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import java.io.File
import java.util.Locale

data class ValidatedAttachment(
    val uri: Uri,
    val context: ChatAttachmentContext
)

object ChatAttachmentProcessor {

    private const val MAX_PHOTO_BYTES = 10L * 1024L * 1024L // 10 MB
    private const val MAX_PDF_BYTES = 5L * 1024L * 1024L // 5 MB
    private const val MAX_TEXT_BYTES = 2L * 1024L * 1024L // 2 MB
    private const val MAX_VIDEO_BYTES = 20L * 1024L * 1024L // 20 MB
    private const val MAX_TEXT_CHARS = 16_000

    fun createCameraCaptureUri(context: Context): Uri {
        val dir = File(context.cacheDir, "chat_attachments").apply { mkdirs() }
        val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun inspectAndValidate(context: Context, uri: Uri): Result<ValidatedAttachment> {
        val resolver = context.contentResolver
        val rawMime = resolver.getType(uri)?.lowercase(Locale.ENGLISH).orEmpty()

        var displayName = "attachment"
        var sizeBytes = -1L

        try {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (nameIdx >= 0) {
                            displayName = cursor.getString(nameIdx)?.takeIf { it.isNotBlank() } ?: displayName
                        }
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                            sizeBytes = cursor.getLong(sizeIdx)
                        }
                    }
                }
        } catch (_: Exception) {
            // Fallback below if provider restricts metadata query
        }

        if (sizeBytes <= 0L) {
            sizeBytes = try {
                resolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: 0L
            } catch (_: Exception) {
                0L
            }.coerceAtLeast(0L)
        }

        val kind = classifyAttachment(rawMime, displayName)
        if (kind == AttachmentKind.UNSUPPORTED) {
            return Result.failure(
                IllegalArgumentException(
                    "Unsupported file type ($displayName). Supported formats: JPG/PNG/WebP photos, PDF documents, TXT/CSV recipe files, or short MP4/WebM videos."
                )
            )
        }

        val maxLimit = when (kind) {
            AttachmentKind.PHOTO -> MAX_PHOTO_BYTES
            AttachmentKind.PDF -> MAX_PDF_BYTES
            AttachmentKind.TEXT_DOCUMENT -> MAX_TEXT_BYTES
            AttachmentKind.VIDEO -> MAX_VIDEO_BYTES
            AttachmentKind.UNSUPPORTED -> 0L
        }

        if (sizeBytes > maxLimit) {
            val maxMb = maxLimit / (1024L * 1024L)
            return Result.failure(
                IllegalArgumentException("File \"$displayName\" exceeds the ${maxMb} MB attachment limit. Please choose a smaller file.")
            )
        }

        var extractedText: String? = null
        var pageCount: Int? = null
        var durationMs: Long? = null

        when (kind) {
            AttachmentKind.TEXT_DOCUMENT -> {
                extractedText = try {
                    resolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
                        val buf = CharArray(MAX_TEXT_CHARS)
                        val count = reader.read(buf)
                        if (count > 0) String(buf, 0, count) else ""
                    }
                } catch (_: Exception) {
                    return Result.failure(IllegalArgumentException("Unable to read text document \"$displayName\"."))
                }
            }

            AttachmentKind.PDF -> {
                pageCount = try {
                    resolver.openFileDescriptor(uri, "r")?.use { pfd ->
                        PdfRenderer(pfd).use { renderer -> renderer.pageCount }
                    }
                } catch (_: Exception) {
                    return Result.failure(IllegalArgumentException("Selected file \"$displayName\" is not a valid readable PDF."))
                }
            }

            AttachmentKind.VIDEO -> {
                durationMs = try {
                    val retriever = MediaMetadataRetriever()
                    try {
                        retriever.setDataSource(context, uri)
                        retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
                    } finally {
                        retriever.release()
                    }
                } catch (_: Exception) {
                    null
                }
            }

            AttachmentKind.PHOTO -> {
                val validStream = try {
                    resolver.openInputStream(uri)?.use { it.read() != -1 } ?: false
                } catch (_: Exception) {
                    false
                }
                if (!validStream) {
                    return Result.failure(IllegalArgumentException("Unable to open image \"$displayName\"."))
                }
            }

            AttachmentKind.UNSUPPORTED -> Unit
        }

        return Result.success(
            ValidatedAttachment(
                uri = uri,
                context = ChatAttachmentContext(
                    displayName = displayName,
                    mimeType = rawMime.ifBlank { "application/octet-stream" },
                    sizeBytes = sizeBytes,
                    kind = kind,
                    extractedText = extractedText,
                    pageCount = pageCount,
                    mediaDurationMs = durationMs
                )
            )
        )
    }

    fun classifyAttachment(mimeType: String, fileName: String): AttachmentKind {
        val m = mimeType.lowercase(Locale.ENGLISH)
        val ext = fileName.substringAfterLast('.', "").lowercase(Locale.ENGLISH)
        return when {
            m in setOf("image/jpeg", "image/jpg", "image/png", "image/webp") ||
                    (m.startsWith("image/") && ext in setOf("jpg", "jpeg", "png", "webp", "")) ||
                    ext in setOf("jpg", "jpeg", "png", "webp") -> AttachmentKind.PHOTO

            m == "application/pdf" || ext == "pdf" -> AttachmentKind.PDF

            m in setOf("text/plain", "text/csv", "text/markdown") ||
                    ext in setOf("txt", "csv", "md") -> AttachmentKind.TEXT_DOCUMENT

            m in setOf("video/mp4", "video/webm") || ext in setOf("mp4", "webm") -> AttachmentKind.VIDEO

            else -> AttachmentKind.UNSUPPORTED
        }
    }
}
