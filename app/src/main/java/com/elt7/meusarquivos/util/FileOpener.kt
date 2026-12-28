package com.elt7.meusarquivos.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.core.content.FileProvider
import com.elt7.meusarquivos.R
import com.elt7.meusarquivos.fs.MimeTypes
import java.io.File

object FileOpener {
    fun uriFor(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
    }

    fun mimeType(file: File): String {
        val mapped = MimeTypes.mimeForName(file.name)
        if (mapped != "*/*") return mapped
        val ext = MimeTypes.extensionOf(file.name)
        val fromSystem = ext?.let { MimeTypeMap.getSingleton().getMimeTypeFromExtension(it) }
        return fromSystem ?: "*/*"
    }

    fun open(context: Context, file: File) {
        startView(context, file, chooser = false)
    }

    fun openWith(context: Context, file: File) {
        startView(context, file, chooser = true)
    }

    fun share(context: Context, files: List<File>) {
        val shareable = files.filter { it.isFile }
        if (shareable.isEmpty()) {
            Toast.makeText(context, R.string.share_folders_unsupported, Toast.LENGTH_SHORT).show()
            return
        }
        val intent = if (shareable.size == 1) {
            val file = shareable.first()
            Intent(Intent.ACTION_SEND).apply {
                type = mimeType(file)
                putExtra(Intent.EXTRA_STREAM, uriFor(context, file))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = "*/*"
                putParcelableArrayListExtra(
                    Intent.EXTRA_STREAM,
                    ArrayList(shareable.map { uriFor(context, it) }),
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
        context.startActivity(Intent.createChooser(intent, context.getString(R.string.share)))
    }

    private fun startView(context: Context, file: File, chooser: Boolean) {
        val uri = uriFor(context, file)
        val mime = mimeType(file)
        val view = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            if (chooser) {
                context.startActivity(Intent.createChooser(view, context.getString(R.string.open_with)))
            } else {
                context.startActivity(view)
            }
        } catch (_: ActivityNotFoundException) {
            if (!chooser) {
                try {
                    context.startActivity(Intent.createChooser(view, context.getString(R.string.open_with)))
                    return
                } catch (_: ActivityNotFoundException) {
                    // fall through
                }
            }
            Toast.makeText(context, R.string.no_app_to_open, Toast.LENGTH_SHORT).show()
        }
    }
}
