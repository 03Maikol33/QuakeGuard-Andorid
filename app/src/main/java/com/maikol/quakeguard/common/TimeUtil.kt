package com.maikol.quakeguard.common

import com.maikol.quakeguard.domain.model.Earthquake
import java.text.SimpleDateFormat
import java.util.*

fun Earthquake.getFormattedTime(): String {
    return try {
        // 1. Definiamo il formato di input (ISO 8601 dall'INGV)
        // Usiamo Locale.US per evitare problemi con i nomi dei mesi o giorni
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        inputFormat.timeZone = TimeZone.getTimeZone("UTC") // L'API invia i dati in UTC

        // 2. Trasformiamo la stringa in un oggetto Date
        val date = inputFormat.parse(time) ?: return time

        // 3. Prepariamo i calendari per il confronto (gestiscono ora solare/legale automaticamente)
        val eventCal = Calendar.getInstance()
        eventCal.time = date

        val nowCal = Calendar.getInstance() // Ora locale attuale

        // 4. Definiamo i formati di output
        val timeFormat = SimpleDateFormat("HH:mm", Locale.ITALY)
        val fullDateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.ITALY)

        // Verifichiamo se è oggi, ieri o altro
        val isToday = eventCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) &&
                eventCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR)

        val yesterdayCal = Calendar.getInstance()
        yesterdayCal.add(Calendar.DAY_OF_YEAR, -1)
        val isYesterday = eventCal.get(Calendar.YEAR) == yesterdayCal.get(Calendar.YEAR) &&
                eventCal.get(Calendar.DAY_OF_YEAR) == yesterdayCal.get(Calendar.DAY_OF_YEAR)

        when {
            isToday -> "Oggi alle ${timeFormat.format(date)}"
            isYesterday -> "Ieri alle ${timeFormat.format(date)}"
            else -> fullDateFormat.format(date)
        }
    } catch (e: Exception) {
        time // Fallback alla stringa originale in caso di errore
    }
}