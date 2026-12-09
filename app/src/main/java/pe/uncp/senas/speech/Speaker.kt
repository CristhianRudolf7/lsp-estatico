package pe.uncp.senas.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/** Texto a voz en español usando el motor del teléfono, con velocidad y tono configurables. */
class Speaker(context: Context) {
    @Volatile private var ready = false
    @Volatile private var speechRate = 1.0f
    @Volatile private var pitch = 1.0f

    private val tts: TextToSpeech = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
            ready = configureLanguage()
            if (ready) {
                tts.setSpeechRate(speechRate)
                tts.setPitch(pitch)
            }
        }
    }

    private fun configureLanguage(): Boolean {
        val candidates = listOf("es-PE", "es-US", "es-ES", "es").map(Locale::forLanguageTag)
        return candidates.any { tts.setLanguage(it) >= TextToSpeech.LANG_AVAILABLE }
    }

    fun configure(rate: Float, pitchValue: Float) {
        speechRate = rate.coerceIn(0.5f, 2.0f)
        pitch = pitchValue.coerceIn(0.5f, 2.0f)
        if (ready) {
            tts.setSpeechRate(speechRate)
            tts.setPitch(pitch)
        }
    }

    fun speak(text: String) {
        if (ready && text.isNotBlank()) {
            tts.setSpeechRate(speechRate)
            tts.setPitch(pitch)
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, text)
        }
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}
