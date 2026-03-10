package com.example.clothshopping.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun QuickContactButtons(
    modifier: Modifier = Modifier,
    supportEmail: String = "wardrobeug.com",
    supportPhone: String = "+256706075226",
    whatsappNumber: String = "256706075226" // country code + number, digits only for wa.me
) {
    val context = LocalContext.current

    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(onClick = {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                putExtra(Intent.EXTRA_EMAIL, arrayOf(supportEmail))
                putExtra(Intent.EXTRA_SUBJECT, "Product Inquiry")
            }
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
            }
        }) {
            Text("Email")
        }
        Button(onClick = {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$supportPhone")
            }
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
            }
        }) {
            Text("Call")
        }
        Button(onClick = {
            // Use https wa.me to avoid requiring the WhatsApp scheme handler
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$whatsappNumber"))
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
            }
        }) {
            Text("WhatsApp")
        }
    }
}


