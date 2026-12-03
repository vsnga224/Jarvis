package com.jarvis.assistant
import android.content.Context; import android.content.Intent
import java.text.SimpleDateFormat; import java.util.Date; import java.util.Locale

class CommandProcessor(private val context: Context, private val speak: (String) -> Unit) {
    fun handle(rawCommand: String) {
        val cmd = rawCommand.lowercase(Locale.getDefault())
        when {
            cmd.contains("open whatsapp") -> openApp("com.whatsapp", "WhatsApp")
            cmd.contains("open youtube") -> openApp("com.google.android.youtube", "YouTube")
            cmd.contains("time") -> speak("The time is " + SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date()))
            cmd.contains("date") -> speak("Today is " + SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(Date()))
            cmd.contains("hello") -> speak("Hello boss. How can I help?")
            else -> speak("Sorry boss, I did not understand: $rawCommand")
        }
    }
    private fun openApp(pkg: String, name: String) {
        val intent = context.packageManager.getLaunchIntentForPackage(pkg)
        if (intent != null) { intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); context.startActivity(intent); speak("Opening $name") } 
        else { speak("$name is not installed") }
    }
}
