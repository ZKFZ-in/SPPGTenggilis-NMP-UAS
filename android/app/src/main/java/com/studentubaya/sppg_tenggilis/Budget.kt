package com.studentubaya.sppg_tenggilis

import java.io.Serializable

data class Budget(
    var id: Int,
    var user_id: Int,
    var category: String,
    var limit_amount: Double,
    var spent_amount: Double = 0.0
) : Serializable
