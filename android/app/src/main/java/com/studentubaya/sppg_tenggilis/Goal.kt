package com.studentubaya.sppg_tenggilis

import java.io.Serializable

data class Goal(
    var id: Int,
    var user_id: Int,
    var title: String,
    var target_amount: Double,
    var current_amount: Double = 0.0,
    var image_url: String = ""
) : Serializable
