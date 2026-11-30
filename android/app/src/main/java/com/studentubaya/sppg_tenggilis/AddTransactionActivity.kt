package com.studentubaya.sppg_tenggilis

import android.app.DatePickerDialog
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.toolbox.Volley
import com.studentubaya.sppg_tenggilis.databinding.ActivityAddTransactionBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import android.util.Log
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import org.json.JSONObject

class AddTransactionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddTransactionBinding
    private val judulPengeluaran = listOf("Makanan", "parkir", "Jajan", "kwi", "belanja shopee", "belanja")
    private val kategoriPengeluaran = listOf("Makan dan Minum", "Belanja", "Hiburan", "Tagihan & TopUp", "Investasi", "Lainnya")
    private val judulPemasukan=listOf("Gaji", "Kiriman Ortu", "Beasiswa", "Freelance", "Jual Barang", "Hadiah / Bonus")
    private val kategoriPemasukan = listOf("Uang Saku", "Gaji / Upah", "Beasiswa", "Penjualan", "Cashback", "Lainnya")
    private var kategoriTerpilih = kategoriPengeluaran
    private var userID = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAddTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val shared: SharedPreferences = getSharedPreferences(packageName, Context.MODE_PRIVATE)
        userID = shared.getInt(LoginActivity.USER_ID,0)

        binding.btnBack.setOnClickListener{finish()}

        val methods = arrayOf("Uang Tunai", "Transfer Bank", "E-Wallet")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, methods)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spPayment.adapter = adapter

        val storageFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        binding.etDate.setText(storageFormat.format(Calendar.getInstance().time))

        binding.etDate.setOnClickListener { showDatePicker() }
        binding.tilDate.setEndIconOnClickListener { showDatePicker() }

        binding.rgTipe.setOnCheckedChangeListener { _, id ->
            showMode(id == R.id.rbPengeluaran)
        }
        showMode(true)

        binding.btnSave.setOnClickListener { save() }
    }

    private fun showMode(isExpense: Boolean){
        kategoriTerpilih = if(isExpense)kategoriPengeluaran else kategoriPemasukan

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, kategoriTerpilih)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spCategory.adapter = adapter

        binding.layoutKhusus.visibility = if(isExpense)View.VISIBLE else View.GONE
    }

    private fun showDatePicker(){
        val calendar: Calendar =  Calendar.getInstance()
        val tahun:Int= calendar.get(Calendar.YEAR)
        val bulan:Int = calendar.get(Calendar.MONTH)
        val tanggal:Int = calendar.get(Calendar.DATE)

        val datePickerDialog = DatePickerDialog(this,
            {_, tahunTerpilih, bulanTerpilih, tanggalTerpilih->
                val selectedDate = Calendar.getInstance()
                selectedDate.set(tahunTerpilih, bulanTerpilih, tanggalTerpilih)
                val storageFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                binding.etDate.setText(storageFormat.format(selectedDate.time))
            },tahun,bulan,tanggal)
        datePickerDialog.show()
    }
    private fun save() {
        val judul = binding.etTitle.text.toString()
        val nilai = binding.etAmount.text.toString()

        if (judul.isEmpty() || nilai.isEmpty()) {
            Toast.makeText(this, "Judul dan nominal wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        val category = kategoriTerpilih[binding.spCategory.selectedItemPosition]
        val type = if (binding.rbPengeluaran.isChecked) "Expense" else "Income"
        val date = binding.etDate.text.toString()

        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/backend/add_transaction.php"
        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                Log.d("trx_api", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    Toast.makeText(this, "Transaksi disimpan", Toast.LENGTH_SHORT).show()
                    finish() // balik ke riwayat, daftar ter-refresh lewat onResume()
                } else {
                    Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Log.e("trx_api", it.message.toString())
                Toast.makeText(this, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams() = hashMapOf(
                "user_id" to userID.toString(),
                "title" to judul,
                "category" to category,
                "type" to type,
                "amount" to nilai,
                "transaction_date" to date
            )
        }
        q.add(stringRequest)
    }

}