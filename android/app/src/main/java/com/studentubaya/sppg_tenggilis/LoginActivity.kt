package com.studentubaya.sppg_tenggilis

import android.content.Context
import android.content.Intent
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
import com.studentubaya.sppg_tenggilis.databinding.ActivityLoginBinding
import org.json.JSONObject

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    companion object {
        const val USER_ID = "USER_ID"
        const val FULL_NAME = "FULL_NAME"
        const val USERNAME = "USERNAME"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Enable edge to edge biarin aja soalnya kalo pake emulator yang baru2 biar status barnya ga hilang
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Cek user udah login apa belom sblmnya
        val sharedFile = packageName
        val shared: SharedPreferences = getSharedPreferences(sharedFile, Context.MODE_PRIVATE)
        val savedUserId = shared.getInt(USER_ID, 0)
        if (savedUserId != 0) {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        // Tombol login dipencet
        binding.btnLogin.setOnClickListener {
            val username = binding.txtUsername.text.toString().trim()
            val password = binding.txtPassword.text.toString().trim()

            if(username == "" || password == "") {
                Toast.makeText(this, "Username dan Password tidak boleh kosong.", Toast.LENGTH_SHORT).show()
            } else {
                val q = Volley.newRequestQueue(this)
                // url emulator
                val url = "http://10.0.2.2/backend/login.php"
                // url real device, ganti pake ip laptop sendiri2 ya
                // val url = "http://192.168.x.x/backend/login.php"

                val stringRequest = object : StringRequest(
                    Request.Method.POST, url,
                    Response.Listener { response ->
                        Log.d("login_api", response)
                        val obj = JSONObject(response)
                        if(obj.getString("result") == "SUCCESS") {
                            val data = obj.getJSONArray("data")
                            val userObj = data.getJSONObject(0)

                            val userId = userObj.getInt("id")
                            val fullName = userObj.getString("full_name")
                            val username = userObj.getString("username")

                            // Simpen session ke shared preference
                            val editor: SharedPreferences.Editor = shared.edit()
                            editor.putInt(USER_ID, userId)
                            editor.putString(FULL_NAME, fullName)
                            editor.putString(USERNAME, username)
                            editor.apply()

                            Toast.makeText(this, "Halo, $fullName!", Toast.LENGTH_SHORT).show()

                            val intent = Intent(this, MainActivity::class.java)
                            startActivity(intent)
                            finish()
                        } else {
                            val msg = obj.getString("message")
                            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

                        }
                    },
                    Response.ErrorListener { error ->
                        val statusCode = error.networkResponse?.statusCode
                        Log.e("login_api", "Error: $error | Status: $statusCode")
                        Toast.makeText(this, "Gagal: $error", Toast.LENGTH_LONG).show()
                    }
                ) {
                    override fun getParams() = hashMapOf(
                        "username" to username,
                        "password" to password
                    )
                }
                q.add(stringRequest)
            }
        }

        binding.btnToRegister.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }
}