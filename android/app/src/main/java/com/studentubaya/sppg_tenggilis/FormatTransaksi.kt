package com.studentubaya.sppg_tenggilis

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.LocalDate
import java.util.Locale

private val idLocal = Locale.forLanguageTag("id-ID")
private val bulan = arrayOf("Jan","Feb","Mar","Apr","Mei","Jun","Jul","Ags","Sep","Okt","Nov","Des")

fun rupiah(amount: Double):String = "Rp " + String.format(idLocal, "%,.0f",amount)

fun rupiahShort(amount: Double):String{
    if(amount >= 1_000_000)
    {
        val df = DecimalFormat("0.##", DecimalFormatSymbols(idLocal))
        return "Rp " + df.format(amount/1_000_000) + " Jt"
    }
    return rupiah(amount)
}

fun dateLabel(date: String): String {
    val d = LocalDate.parse(date)
    val today = LocalDate.now()
    val text = "${d.dayOfMonth} ${bulan[d.monthValue - 1]}"
    return when (d) {
        today -> "Hari ini • $text"
        today.minusDays(1) -> "Kemarin • $text"
        else -> text
    }
}