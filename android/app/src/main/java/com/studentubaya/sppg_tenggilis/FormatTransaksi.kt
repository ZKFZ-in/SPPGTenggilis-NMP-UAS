package com.studentubaya.sppg_tenggilis

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val bulan = arrayOf(
    "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
    "Jul", "Ags", "Sep", "Okt", "Nov", "Des"
)

fun rupiah(amount: Double): String {
    var angka = amount.toLong()
    var negatif = false
    if (angka < 0) {
        negatif = true
        angka = -angka
    }
    val str = angka.toString()
    var hasil = ""
    var hitung = 0
    for (i in str.length - 1 downTo 0) {
        if (hitung > 0 && hitung % 3 == 0) {
            hasil = "." + hasil
        }
        hasil = str[i] + hasil
        hitung++
    }
    if (negatif) {
        return "-Rp $hasil"
    }
    return "Rp $hasil"
}

fun rupiahShort(amount: Double): String {
    if (amount >= 1000000) {
        val juta = (amount / 100000).toLong()
        val depan = juta / 10
        val koma = juta % 10
        if (koma == 0L) {
            return "Rp $depan Jt"
        }
        return "Rp $depan,$koma Jt"
    }
    return rupiah(amount)
}

fun dateLabel(date: String): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val calToday = Calendar.getInstance()
    val todayStr = sdf.format(calToday.time)

    calToday.add(Calendar.DAY_OF_MONTH, -1)
    val yesterdayStr = sdf.format(calToday.time)

    val parts = date.split("-")
    if (parts.size == 3) {
        val dayNum = parts[2].toInt()
        val monthNum = parts[1].toInt()
        val text = "$dayNum ${bulan[monthNum - 1]}"
        return when (date) {
            todayStr -> "Hari ini • $text"
            yesterdayStr -> "Kemarin • $text"
            else -> text
        }
    }
    return date
}