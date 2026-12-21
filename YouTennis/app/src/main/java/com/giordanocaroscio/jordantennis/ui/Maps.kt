package com.giordanocaroscio.jordantennis.ui

import com.giordanocaroscio.jordantennis.ui.theme.BorderSoft
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.giordanocaroscio.jordantennis.data.Place
import com.giordanocaroscio.jordantennis.ui.theme.Ball

/** Apre il luogo in Google Maps (o nel browser se l'app non c'è). */
object Maps {
    fun query(place: Place): String = listOf(place.name, place.address).filter { it.isNotBlank() }.joinToString(", ")

    fun open(context: Context, query: String) {
        if (query.isBlank()) return
        val uri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(query))
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "Nessuna app per le mappe", Toast.LENGTH_SHORT).show()
        }
    }
}

/** Pulsante d'azione sobrio: icona e testo crema, bordo sottile. */
@Composable
fun ActionChip(icon: ImageVector, text: String, onClick: () -> Unit) {
    Row(
        Modifier.clip(RoundedCornerShape(8.dp)).border(1.dp, BorderSoft, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = Ball, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, color = Ball, fontWeight = FontWeight.Medium, fontSize = 12.sp)
    }
}

/** Pulsante mappa: apre l'indirizzo in Google Maps. */
@Composable
fun MapChip(text: String = "Mappa", onClick: () -> Unit) = ActionChip(Icons.Filled.Place, text, onClick)
