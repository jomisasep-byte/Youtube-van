package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.net.URLEncoder

object WhatsAppHelper {
    const val DISPLAY_NUMBER = "083196981791"
    const val INTERNATIONAL_NUMBER = "6283196981791"

    fun openWhatsApp(
        context: Context,
        message: String = "Halo YOUTUBE RIVANKHAND, saya ingin bertanya tentang Shinobi Research System."
    ) {
        val encoded = URLEncoder.encode(message, "UTF-8")
        val uri = Uri.parse("https://wa.me/$INTERNATIONAL_NUMBER?text=$encoded")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(
                context,
                "Unable to open WhatsApp directly. Contact: $DISPLAY_NUMBER",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun openUrl(context: Context, url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "No app available to open link.", Toast.LENGTH_SHORT).show()
        }
    }
}
