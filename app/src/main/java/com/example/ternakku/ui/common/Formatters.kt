// [UI-FORMATTERS] Formats Rupiah currency ("Rp 15.000.000") and converts YYYY-MM-DD dates for display/DatePicker.
// KEYWORDS: formatter, rupiah, currency, date, iso-date
package com.example.ternakku.ui.common

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object Formatters {
    private val INDONESIAN_MONTHS = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    fun formatRupiah(amount: Int): String {
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = '.'
        }
        val formatter = DecimalFormat("#,###", symbols)
        return "Rp ${formatter.format(amount.toLong())}"
    }

    fun formatBirthDateDisplay(isoDate: String?): String {
        val raw = isoDate?.trim().orEmpty()
        if (raw.isEmpty()) return "Belum diisi"
        val parts = raw.split("-")
        if (parts.size != 3) return raw
        val year = parts[0]
        val monthIdx = parts[1].toIntOrNull()?.minus(1) ?: return raw
        val day = parts[2].toIntOrNull() ?: return raw
        if (monthIdx !in INDONESIAN_MONTHS.indices) return raw
        return "$day ${INDONESIAN_MONTHS[monthIdx]} $year"
    }

    fun epochMillisToIsoDate(epochMillis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(Date(epochMillis))
    }

    fun isoDateToEpochMillis(isoDate: String?): Long? {
        val raw = isoDate?.trim().orEmpty()
        if (raw.isEmpty()) return null
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                isLenient = false
                timeZone = TimeZone.getTimeZone("UTC")
            }
            sdf.parse(raw)?.time
        } catch (_: Exception) {
            null
        }
    }
}
