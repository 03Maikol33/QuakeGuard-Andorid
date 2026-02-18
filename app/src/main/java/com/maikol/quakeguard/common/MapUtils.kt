package com.maikol.quakeguard.ui.common

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory

// 1. Metodo per decidere il colore in base alla magnitudo
fun getColorForMagnitude(magnitude: Double): Color {
    return when {
        magnitude < 2.5 -> Color(0xFF4CAF50) // Verde
        magnitude < 3.5 -> Color(0xFFFFEB3B) // Giallo
        magnitude < 5.5 -> Color(0xFFF44336) // Rosso
        else -> Color(0xFF5E00FF)            // Viola
    }
}

// 2. Metodo per trasformare il cerchio Vector in un'icona colorata per la mappa
fun getDescriptorFromVector(
    context: Context,
    @DrawableRes vectorResId: Int,
    color: Color
): BitmapDescriptor? {
    val drawable = ContextCompat.getDrawable(context, vectorResId) ?: return null

    // Coloriamo il cerchio
    DrawableCompat.setTint(drawable, color.toArgb())

    drawable.setBounds(0, 0, drawable.intrinsicWidth, drawable.intrinsicHeight)
    val bitmap = Bitmap.createBitmap(
        drawable.intrinsicWidth,
        drawable.intrinsicHeight,
        Bitmap.Config.ARGB_8888
    )
    val canvas = Canvas(bitmap)
    drawable.draw(canvas)
    return BitmapDescriptorFactory.fromBitmap(bitmap)
}