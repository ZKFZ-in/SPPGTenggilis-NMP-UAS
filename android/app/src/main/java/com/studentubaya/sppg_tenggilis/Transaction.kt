package com.studentubaya.sppg_tenggilis

import java.io.Serializable

data class Transaction(
    var id: Int,
    var user_id: Int,
    var title: String,
    var category: String,
    var type: String,
    var amount: Double,
    var transaction_date: String,
    var is_recurring: Int = 0,
    var is_split_bill: Int = 0,
    var friend_phone: String = "",
    var split_amount: Double = 0.0,
    var receipt_photo: String? = null
) : Serializable
