package com.studentubaya.sppg_tenggilis

import android.app.DatePickerDialog
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.studentubaya.sppg_tenggilis.databinding.ActivityUpdateSaldoBinding
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class UpdateSaldoActivity : AppCompatActivity() {
    private lateinit var binding: ActivityUpdateSaldoBinding
    private var userId: Int = 0
    private var selectedDate: String = ""

    companion object {
        const val EXTRA_BALANCE = "EXTRA_BALANCE"
        const val EXTRA_PAYDAY = "EXTRA_PAYDAY"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityUpdateSaldoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val shared: SharedPreferences = getSharedPreferences(packageName, Context.MODE_PRIVATE)
        userId = shared.getInt(LoginActivity.USER_ID, 0)

        val currentBalance = intent.getDoubleExtra(EXTRA_BALANCE, 0.0)
        selectedDate = intent.getStringExtra(EXTRA_PAYDAY) ?: ""

        if (currentBalance > 0) {
            binding.edtSaldo.setText(currentBalance.toLong().toString())
        }
        if (selectedDate.isNotEmpty()) {
            binding.edtPayday.setText(selectedDate)
        }

        binding.btnBack.setOnClickListener { finish() }
        binding.btnBatalSaldo.setOnClickListener { finish() }
        binding.edtPayday.setOnClickListener { showDatePicker() }

        binding.btnSimpanSaldo.setOnClickListener {
            val inputText = binding.edtSaldo.text.toString().trim()
            val newBalance = try { inputText.toDouble() } catch (e: Exception) { -1.0 }

            if (newBalance == null || newBalance < 0) {
                Toast.makeText(this, "Saldo ga boleh kosong", Toast.LENGTH_SHORT).show()
            } else if (selectedDate.isEmpty()) {
                Toast.makeText(this, "Pilih tanggal kiriman berikutnya dulu...", Toast.LENGTH_SHORT).show()
            } else {
                updateSurvival(newBalance, selectedDate)
            }
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val dpd = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                val picked = Calendar.getInstance()
                picked.set(selectedYear, selectedMonth, selectedDay, 0, 0, 0)

                val todayEnd = Calendar.getInstance()
                todayEnd.set(Calendar.HOUR_OF_DAY, 23)
                todayEnd.set(Calendar.MINUTE, 59)
                todayEnd.set(Calendar.SECOND, 59)

                if (picked.after(todayEnd)) {
                    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    selectedDate = fmt.format(picked.time)
                    binding.edtPayday.setText(selectedDate)
                } else {
                    Toast.makeText(this, "Pilih tanggal minimal besok...", Toast.LENGTH_SHORT).show()
                }
            },
            year, month, day
        )
        dpd.show()
    }

    private fun updateSurvival(newBalance: Double, targetDate: String) {
        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/backend/update_survival.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                Log.d("survival_api", response)
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "SUCCESS") {
                        Toast.makeText(this, "Target Survival diupdate!", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Log.e("survival_api", "JSON Error: ${e.message}")
                    Toast.makeText(this, "Format respon server tidak valid", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Toast.makeText(this, "Gagal konek ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["user_id"] = userId.toString()
                params["current_balance"] = newBalance.toLong().toString()
                params["next_payday_date"] = targetDate
                return params
            }
        }
        q.add(stringRequest)
    }
}