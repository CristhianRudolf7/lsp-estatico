package pe.uncp.senas.util

import android.content.Context
import android.content.Intent

object ShareHelper {
    fun shareText(context: Context, text: String, title: String = "Compartir traducción LSP") {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, clean)
        }
        val chooser = Intent.createChooser(sendIntent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
