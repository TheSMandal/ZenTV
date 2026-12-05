package app.netlify.zayntv

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import app.netlify.zayntv.data.Prefs

/**
 * Auto Start TV: when the TV is switched on, open ZaynTV automatically —
 * but only when the owner turned the setting on in Settings.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != "android.intent.action.QUICKBOOT_POWERON"
        ) return
        if (!Prefs(context).autoStart) return
        val launch = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(launch)
    }
}
