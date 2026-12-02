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
import com.studentubaya.sppg_tenggilis.databinding.ActivityGoalFormBinding
import org.json.JSONObject

class GoalFormActivity : AppCompatActivity() {
    private lateinit var binding: ActivityGoalFormBinding
    private var userId: Int = 0
    private var existingGoal: Goal? = null

    companion object {
        const val EXTRA_GOAL = "EXTRA_GOAL"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityGoalFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val shared: SharedPreferences = getSharedPreferences(packageName, Context.MODE_PRIVATE)
        userId = shared.getInt(LoginActivity.USER_ID, 0)

        existingGoal = intent.getSerializableExtra(EXTRA_GOAL) as? Goal

        val goal = existingGoal
        if (goal != null) {
            binding.txtGoalFormTitle.text = "Edit Target Tabungan"
            binding.etGoalTitle.setText(goal.title)
            binding.etGoalTarget.setText(goal.target_amount.toLong().toString())
            binding.etGoalInitial.setText(goal.current_amount.toLong().toString())
            binding.etGoalImageUrl.setText(goal.image_url)
        }

        binding.btnBack.setOnClickListener { finish() }
        binding.btnBatalGoal.setOnClickListener { finish() }

        binding.btnSimpanGoal.setOnClickListener {
            val title = binding.etGoalTitle.text.toString().trim()
            val targetStr = binding.etGoalTarget.text.toString().trim()
            val currentStr = binding.etGoalInitial.text.toString().trim()
            val imageUrl = binding.etGoalImageUrl.text.toString().trim()

            val targetVal = try { targetStr.toDouble() } catch (e: Exception) { -1.0 }
            val currentVal = try { currentStr.toDouble() } catch (e: Exception) { 0.0 }

            if (title.isEmpty() || targetVal == null || targetVal <= 0) {
                Toast.makeText(this, "Nama target dan nominal wajib diisi", Toast.LENGTH_SHORT).show()
            } else if (currentVal < 0) {
                Toast.makeText(this, "Nominal terkumpul tidak boleh negatif", Toast.LENGTH_SHORT).show()
            } else if (existingGoal == null) {
                saveGoal(title, targetVal, currentVal, imageUrl)
            } else {
                updateGoal(existingGoal!!.id, title, targetVal, currentVal, imageUrl)
            }
        }
    }

    private fun saveGoal(title: String, targetAmount: Double, initialAmount: Double, imageUrl: String) {
        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/backend/add_goal.php"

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
                Toast.makeText(this, "Gagal menyimpan target", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["user_id"] = userId.toString()
                params["title"] = title
                params["target_amount"] = targetAmount.toString()
                params["current_amount"] = initialAmount.toString()
                params["image_url"] = imageUrl
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun updateGoal(
        goalId: Int,
        title: String,
        targetAmount: Double,
        currentAmount: Double,
        imageUrl: String
    ) {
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
                Toast.makeText(this, "Gagal mengupdate target", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = goalId.toString()
                params["user_id"] = userId.toString()
                params["title"] = title
                params["target_amount"] = targetAmount.toString()
                params["current_amount"] = currentAmount.toString()
                params["image_url"] = imageUrl
                return params
            }
        }
        q.add(stringRequest)
    }
}