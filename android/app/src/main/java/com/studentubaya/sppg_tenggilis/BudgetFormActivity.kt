package com.studentubaya.sppg_tenggilis

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.studentubaya.sppg_tenggilis.databinding.ActivityBudgetFormBinding
import org.json.JSONObject

class BudgetFormActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBudgetFormBinding
    private var userId: Int = 0
    private var existingBudget: Budget? = null
    private var maxAvailable: Double = 0.0
    private val kategoriList = arrayOf(
        "Makan dan Minum",
        "Transportasi",
        "Belanja",
        "Hiburan",
        "Tagihan & TopUp",
        "Investasi",
        "Lainnya"
    )

    companion object {
        const val EXTRA_BUDGET = "EXTRA_BUDGET"
        const val EXTRA_MAX_AVAILABLE = "EXTRA_MAX_AVAILABLE"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityBudgetFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val shared: SharedPreferences = getSharedPreferences(packageName, Context.MODE_PRIVATE)
        userId = shared.getInt(LoginActivity.USER_ID, 0)

        existingBudget = intent.getSerializableExtra(EXTRA_BUDGET) as? Budget
        maxAvailable = intent.getDoubleExtra(EXTRA_MAX_AVAILABLE, 0.0)
        if (maxAvailable < 0.0) {
            maxAvailable = 0.0
        }

        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            kategoriList
        )
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spBudgetCategory.adapter = spinnerAdapter

        binding.txtAvailableBalance.text =
            "Saldo tersedia untuk dialokasikan: ${rupiah(maxAvailable)}"

        val budget = existingBudget
        if (budget != null) {
            binding.txtFormTitle.text = "Ubah Batas Alokasi Dana"
            val idx = kategoriList.indexOf(budget.category)
            if (idx >= 0) {
                binding.spBudgetCategory.setSelection(idx)
            }
            binding.spBudgetCategory.isEnabled = false
            binding.etBudgetLimit.setText(budget.limit_amount.toLong().toString())
        }

        binding.btnBack.setOnClickListener { finish() }
        binding.btnBatalBudget.setOnClickListener { finish() }

        binding.btnSimpanBudget.setOnClickListener {
            val category = kategoriList[binding.spBudgetCategory.selectedItemPosition]
            val limitStr = binding.etBudgetLimit.text.toString().trim()
            val limitVal = try { limitStr.toDouble() } catch (e: Exception) { -1.0 }

            if (limitVal == null || limitVal <= 0) {
                Toast.makeText(this, "Nominal alokasi dana harus lebih dari 0", Toast.LENGTH_SHORT).show()
            } else if (existingBudget == null) {
                saveBudget(category, limitVal)
            } else {
                updateBudget(existingBudget!!.id, limitVal)
            }
        }
    }

    private fun saveBudget(category: String, limitAmount: Double) {
        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/backend/add_budget.php"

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
                Toast.makeText(this, "Gagal menyimpan alokasi dana", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["user_id"] = userId.toString()
                params["category"] = category
                params["limit_amount"] = limitAmount.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun updateBudget(budgetId: Int, limitAmount: Double) {
        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/backend/update_budget.php"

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
                Toast.makeText(this, "Gagal mengupdate alokasi dana", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = budgetId.toString()
                params["user_id"] = userId.toString()
                params["limit_amount"] = limitAmount.toString()
                return params
            }
        }
        q.add(stringRequest)
    }
}