package com.studentubaya.sppg_tenggilis

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.studentubaya.sppg_tenggilis.databinding.ActivityNabungGoalBinding
import org.json.JSONObject

class NabungGoalActivity : AppCompatActivity() {
    private lateinit var binding: ActivityNabungGoalBinding
    private lateinit var goal: Goal
    private var userId: Int = 0

    companion object {
        const val EXTRA_GOAL = "EXTRA_GOAL"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityNabungGoalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val extra = intent.getSerializableExtra(EXTRA_GOAL) as? Goal
        if (extra == null) {
            Toast.makeText(this, "Data target tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        goal = extra

        val shared: SharedPreferences = getSharedPreferences(packageName, Context.MODE_PRIVATE)
        userId = shared.getInt(LoginActivity.USER_ID, 0)

        binding.txtNabungTitle.text = goal.title
        binding.txtNabungInfo.text =
            "Terkumpul: ${rupiah(goal.current_amount)} / ${rupiah(goal.target_amount)}"

        binding.btnBack.setOnClickListener { finish() }
        binding.btnBatalNabung.setOnClickListener { finish() }

        binding.btnSimpanNabung.setOnClickListener {
            val addStr = binding.etAddSavingAmount.text.toString().trim()
            val addVal = addStr.toDoubleOrNull()

            if (addVal == null || addVal <= 0) {
                Toast.makeText(this, "Nominal setoran harus lebih dari 0", Toast.LENGTH_SHORT).show()
            } else {
                addSaving(goal.id, addVal)
            }
        }
    }

    private fun addSaving(goalId: Int, addAmount: Double) {
        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/backend/update_goal.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                val obj = JSONObject(response)
                Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                if (obj.getString("result") == "SUCCESS") {
                    finish()
                }
            },
            Response.ErrorListener {
                Toast.makeText(this, "Gagal menambah tabungan", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = goalId.toString()
                params["user_id"] = userId.toString()
                params["add_amount"] = addAmount.toString()
                return params
            }
        }
        q.add(stringRequest)
    }
}