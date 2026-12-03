package com.studentubaya.sppg_tenggilis

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.studentubaya.sppg_tenggilis.databinding.ActivityEditPasswordBinding
import org.json.JSONObject

class EditPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditPasswordBinding
    private var userId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityEditPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val shared: SharedPreferences = getSharedPreferences(packageName, Context.MODE_PRIVATE)
        userId = shared.getInt(LoginActivity.USER_ID, 0)

        binding.btnSavePassword.setOnClickListener {
            val password = binding.txtNewPassword.text.toString().trim()
            val confirmPassword = binding.txtConfirmNewPassword.text.toString().trim()

            if (password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Password dan konfirmasi password wajib diisi", Toast.LENGTH_SHORT).show()
            } else if (password != confirmPassword) {
                Toast.makeText(this, "Password tidak cocok!", Toast.LENGTH_SHORT).show()
            } else {
                updatePassword(password)
            }
        }

        binding.btnBackPassword.setOnClickListener {
            finish()
        }

        binding.btnCancelPassword.setOnClickListener {
            finish()
        }
    }

    private fun updatePassword(newPassword: String) {
        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/backend/update_password.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                Log.d("edit_password_api", response)
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "SUCCESS") {
                        Toast.makeText(this, "Password berhasil diubah!", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        val msg = obj.getString("message")
                        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Log.e("edit_password_api", "JSON Error: ${e.message}")
                    Toast.makeText(this, "Format respon server tidak valid", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener { error ->
                val statusCode = error.networkResponse?.statusCode
                Log.e("edit_password_api", "Error: $error | Status: $statusCode")
                Toast.makeText(this, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams() = hashMapOf(
                "user_id" to userId.toString(),
                "password" to newPassword
            )
        }
        q.add(stringRequest)
    }
}