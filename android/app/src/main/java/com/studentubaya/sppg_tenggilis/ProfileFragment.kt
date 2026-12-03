package com.studentubaya.sppg_tenggilis

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.studentubaya.sppg_tenggilis.databinding.FragmentProfileBinding
import org.json.JSONObject

class ProfileFragment : Fragment() {
    private lateinit var binding: FragmentProfileBinding
    private var userId: Int = 0
    private var fullName: String = "User"
    private var username: String = ""
    private var currentBalance: Double = 0.0
    private var survivalStatus: String = "Belum diset"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val shared: SharedPreferences = requireActivity()
            .getSharedPreferences(requireActivity().packageName, Context.MODE_PRIVATE)
        userId = shared.getInt(LoginActivity.USER_ID, 0)
        fullName = shared.getString(LoginActivity.FULL_NAME, "User") ?: "User"
        username = shared.getString(LoginActivity.USERNAME, "") ?: ""

        binding.txtProfileName.text = fullName
        binding.txtProfileUserId.text = "ID Akun: #$userId • SPPG Tenggilis"
        if (username != "") {
            binding.txtProfileUserId.text = "@$username • ID Akun: #$userId"
        } else {
            binding.txtProfileUserId.text = "ID Akun: #$userId • SPPG Tenggilis"
        }
        if (fullName != "") {
            binding.txtAvatarInitial.text = fullName.substring(0, 1).uppercase()
        }

        binding.cardProfile.setOnClickListener {
            // Sesuaikan nama EditProfileActivity jika nama class di projectmu berbeda
            val intent = Intent(requireContext(), EditProfileActivity::class.java)
            intent.putExtra(LoginActivity.FULL_NAME, fullName)
            intent.putExtra(LoginActivity.USERNAME, username)
            startActivity(intent)
        }

        binding.btnShareApp.setOnClickListener {
            val pesan = "Halo! Aku lagi pakai aplikasi SPPGTenggilis buat pantau batas jajan harian. " +
                    "Status keuanganku sekarang: $survivalStatus (Saldo: ${rupiah(currentBalance)})."
            val sendIntent = Intent(Intent.ACTION_SEND)
            sendIntent.type = "text/plain"
            sendIntent.putExtra(Intent.EXTRA_TEXT, pesan)
            startActivity(Intent.createChooser(sendIntent, "Bagikan lewat"))
        }

        binding.btnCallSupport.setOnClickListener {
            val webIntent = Intent(Intent.ACTION_VIEW)
            webIntent.data = Uri.parse("https://www.ubaya.ac.id")
            startActivity(webIntent)
        }

        binding.btnOpenMaps.setOnClickListener {
            val mapUri = Uri.parse("geo:-7.3204,112.7676?q=Universitas+Surabaya+Kampus+Tenggilis")
            val mapIntent = Intent(Intent.ACTION_VIEW, mapUri)
            startActivity(mapIntent)
        }

        binding.btnLogoutProfile.setOnClickListener {
            val editor: SharedPreferences.Editor = shared.edit()
            editor.clear()
            editor.apply()

            Toast.makeText(activity, "Berhasil logout :D", Toast.LENGTH_SHORT).show()

            val intent = Intent(requireContext(), LoginActivity::class.java)
            startActivity(intent)
            requireActivity().finish()
        }
    }

    override fun onResume() {
        super.onResume()

        val shared: SharedPreferences = requireActivity()
            .getSharedPreferences(requireActivity().packageName, Context.MODE_PRIVATE)
        fullName = shared.getString(LoginActivity.FULL_NAME, "User") ?: "User"
        binding.txtProfileName.text = fullName
        if (fullName.isNotEmpty()) {
            binding.txtAvatarInitial.text = fullName.substring(0, 1).uppercase()
        }

        if (userId != 0) {
            loadProfileSummary()
        }
    }

    private fun loadProfileSummary() {
        val q = Volley.newRequestQueue(requireContext())
        val url = "http://10.0.2.2/backend/get_home_summary.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                if (activity != null) {
                    Log.d("profile_api", response)
                    try {
                        val obj = JSONObject(response)
                        if (obj.getString("result") == "SUCCESS") {
                            val dataArray = obj.getJSONArray("data")
                            val data = dataArray.getJSONObject(0)

                            currentBalance = data.getDouble("current_balance")
                            survivalStatus = data.getString("survival_status")

                            if (!data.isNull("username")) {
                                username = data.getString("username")
                                val sharedFile = requireActivity().packageName
                                val shared: SharedPreferences =
                                    requireActivity().getSharedPreferences(sharedFile, Context.MODE_PRIVATE)
                                val editor: SharedPreferences.Editor = shared.edit()
                                editor.putString(LoginActivity.USERNAME, username)
                                editor.apply()

                                binding.txtProfileUserId.text = "@$username • ID Akun: #$userId"
                            }

                            var paydayDate = "-"
                            if (!data.isNull("next_payday_date")) {
                                val rawDate = data.getString("next_payday_date")
                                if (rawDate.isNotEmpty()) {
                                    paydayDate = rawDate
                                }
                            }

                            binding.txtProfileBalance.text = rupiah(currentBalance)
                            binding.txtProfilePayday.text = paydayDate
                            binding.txtProfileStatus.text = "Status: $survivalStatus"
                        }
                    } catch (e: Exception) {
                        Log.e("profile_api", "JSON Error: ${e.message}")
                    }
                }
            },
            Response.ErrorListener { error ->
                if (activity != null) {
                    Log.e("profile_api", "Error: ${error.message}")
                }
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["user_id"] = userId.toString()
                return params
            }
        }
        q.add(stringRequest)
    }
}