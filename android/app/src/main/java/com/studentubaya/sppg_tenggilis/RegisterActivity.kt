package com.studentubaya.sppg_tenggilis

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
import com.studentubaya.sppg_tenggilis.databinding.ActivityRegisterBinding
import org.json.JSONObject

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        binding.btnRegister.setOnClickListener {
            val fullName = binding.txtFullName.text.toString().trim()
            val username = binding.txtRegUsername.text.toString().trim()
            val password = binding.txtRegPassword.text.toString().trim()
            val confirmPassword = binding.txtConfirmPassword.text.toString().trim()

            if (fullName == "" || username == "" || password == "" || confirmPassword == "") {
                Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show()
            } else if (password != confirmPassword) {
                Toast.makeText(this, "Konfirmasi password tidak cocok!", Toast.LENGTH_SHORT).show()
            } else {
                registerUser(fullName, username, password)
            }
        }

        binding.btnBackToLogin.setOnClickListener {
            finish()
        }

    }

    private fun registerUser(fullName: String, username: String, password: String) {
        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/backend/register.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                Log.d("register_api", response)
                val obj = JSONObject(response)
                if (obj.getString("result") == "SUCCESS") {
                    Toast.makeText(this, "Akun berhasil dibuat! Silakan login.", Toast.LENGTH_SHORT)
                        .show()
                    finish()
                } else {
                    val msg = obj.getString("message")
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener { error ->
                val statusCode = error.networkResponse?.statusCode
                Log.e("register_api", "Error: $error | Status: $statusCode")
                Toast.makeText(this, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams() = hashMapOf(
                "full_name" to fullName,
                "username" to username,
                "password" to password
            )
        }
        q.add(stringRequest)
    }
}