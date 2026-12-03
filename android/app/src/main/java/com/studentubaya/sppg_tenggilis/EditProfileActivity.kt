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
import com.studentubaya.sppg_tenggilis.databinding.ActivityEditProfileBinding
import org.json.JSONObject

class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private var userId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        val shared: SharedPreferences = getSharedPreferences(packageName, Context.MODE_PRIVATE)
        userId = shared.getInt(LoginActivity.USER_ID, 0)
        var currentName = shared.getString(LoginActivity.FULL_NAME, "") ?: ""
        var currentUsername = shared.getString(LoginActivity.USERNAME, "") ?: ""

        binding.txtEditUserId.text = "ID Akun: #$userId • SPPG Tenggilis"
        binding.txtEditFullName.setText(currentName)
        binding.txtEditUsername.setText(currentUsername)
        binding.txtPreviewName.text = currentName

        if (currentName.isNotEmpty()) {
            binding.txtEditAvatarInitial.text = currentName.substring(0, 1).uppercase()
        }

        binding.btnSaveProfile.setOnClickListener {
            val newFullName = binding.txtEditFullName.text.toString().trim()
            val newUsername = binding.txtEditUsername.text.toString().trim()

            if (newFullName == "") {
                Toast.makeText(this, "Nama lengkap tidak boleh kosong.", Toast.LENGTH_SHORT).show()
            } else {
                val q = Volley.newRequestQueue(this)
                val url = "http://10.0.2.2/backend/update_profile.php"

                val stringRequest = object : StringRequest(
                    Request.Method.POST, url,
                    Response.Listener { response ->
                        Log.d("edit_profile_api", response)
                        try {
                            val obj = JSONObject(response)
                            if (obj.getString("result") == "SUCCESS") {
                                val editor: SharedPreferences.Editor = shared.edit()
                                editor.putString(LoginActivity.FULL_NAME, newFullName)
                                editor.putString(LoginActivity.USERNAME, newUsername)
                                editor.apply()

                                Toast.makeText(this, "Profil berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                                finish()
                            } else {
                                val msg = obj.getString("message")
                                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Log.e("edit_profile_api", "JSON Error: ${e.message}")
                            Toast.makeText(this, "Format respon server ga valid", Toast.LENGTH_SHORT).show()
                        }
                    },
                    Response.ErrorListener { error ->
                        val statusCode = error.networkResponse?.statusCode
                        Log.e("edit_profile_api", "Error: $error | Status: $statusCode")
                        Toast.makeText(this, "Gagal: $error", Toast.LENGTH_LONG).show()
                    }
                ) {
                    override fun getParams() = hashMapOf(
                        "user_id" to userId.toString(),
                        "full_name" to newFullName,
                        "username" to newUsername
                    )
                }
                q.add(stringRequest)
            }
        }

        binding.btnBackEdit.setOnClickListener {
            finish()
        }

        binding.btnCancelEdit.setOnClickListener {
            finish()
        }

        binding.btnEditPassword.setOnClickListener {
            val intent = Intent(this, EditPasswordActivity::class.java)
            startActivity(intent)
        }
    }
}