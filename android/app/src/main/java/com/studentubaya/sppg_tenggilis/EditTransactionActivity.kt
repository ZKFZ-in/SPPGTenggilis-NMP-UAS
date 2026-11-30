package com.studentubaya.sppg_tenggilis

import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.studentubaya.sppg_tenggilis.databinding.ActivityEditTransactionBinding
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditTransactionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditTransactionBinding
    private lateinit var transaksi: Transaction
    private val judulPengeluaran =
        listOf("Makanan", "parkir", "Jajan", "kwi", "belanja shopee", "belanja")
    private val kategoriPengeluaran =
        listOf("Makan dan Minum", "Belanja", "Hiburan", "Tagihan & TopUp", "Investasi", "Lainnya")
    private val judulPemasukan =
        listOf("Gaji", "Kiriman Ortu", "Beasiswa", "Freelance", "Jual Barang", "Hadiah / Bonus")
    private val kategoriPemasukan =
        listOf("Uang Saku", "Gaji / Upah", "Beasiswa", "Penjualan", "Cashback", "Lainnya")
    private var kategoriTerpilih = kategoriPengeluaran
    private var userID = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityEditTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        transaksi = intent.getSerializableExtra("transaction") as Transaction

        val shared = getSharedPreferences(packageName, Context.MODE_PRIVATE)
        userID = shared.getInt(LoginActivity.USER_ID, 0)

        binding.btnBack.setOnClickListener { finish() }

        val metode = arrayOf("Uang Tunai", "Transfer Bank", "E-Wallet")
        val payAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, metode)
        payAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spPayment.adapter = payAdapter

        binding.etTitle.setText(transaksi.title)
        binding.etAmount.setText(transaksi.amount.toLong().toString())
        binding.etDate.setText(transaksi.transaction_date)

        val isPengeluaran = transaksi.type == "Expense"
        if (isPengeluaran) binding.rbPengeluaran.isChecked =
            true else binding.rbPemasukan.isChecked = true
        showMode(isPengeluaran, transaksi.category)
        binding.cbSplit.isChecked = transaksi.is_split_bill == 1

        binding.rgTipe.setOnCheckedChangeListener { _, id ->
            showMode(id == R.id.rbPengeluaran, null)
        }

        binding.etDate.setOnClickListener { showDatePicker() }
        binding.tilDate.setEndIconOnClickListener { showDatePicker() }
        binding.btnSave.setOnClickListener { save() }
        binding.btnCancel.setOnClickListener { finish() }
        binding.btnDelete.setOnClickListener { ConfirmDelete() }
    }

    private fun showMode(isPengeluaran: Boolean, pilihan: String?) {
        val daftar = (if (isPengeluaran) kategoriPengeluaran else kategoriPemasukan).toMutableList()
        if (pilihan != null && !daftar.contains(pilihan)) daftar.add(0, pilihan)
        kategoriTerpilih = daftar

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, daftar)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spCategory.adapter = adapter
        if (pilihan != null) binding.spCategory.setSelection(daftar.indexOf(pilihan))

        binding.layoutKhusus.visibility = if (isPengeluaran) View.VISIBLE else View.GONE
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, y, m, d ->
                val picked = Calendar.getInstance()
                picked.set(y, m, d)
                val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                binding.etDate.setText(fmt.format(picked.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DATE)
        ).show()
    }

    private fun save() {
        val judul = binding.etTitle.text.toString().trim()
        val nilai = binding.etAmount.text.toString().trim()

        if (judul.isEmpty() || nilai.isEmpty()) {
            Toast.makeText(this, "Judul dan nominal wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }
        val kategori = kategoriTerpilih[binding.spCategory.selectedItemPosition]
        val tipe = if (binding.rbPengeluaran.isChecked) "Expense" else "Income"
        val tanggal = binding.etDate.text.toString()
        val isSplit = if (tipe == "Expense" && binding.cbSplit.isChecked) 1 else 0

        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/backend/update_transaction.php"
        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    Toast.makeText(this, "Transaksi diperbarui", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Toast.makeText(this, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams() = hashMapOf(
                "id" to transaksi.id.toString(),
                "user_id" to userID.toString(),
                "title" to judul,
                "category" to kategori,
                "type" to tipe,
                "amount" to nilai,
                "transaction_date" to tanggal,
                "is_recurring" to transaksi.is_recurring.toString(),
                "is_split_bill" to isSplit.toString(),
                "friend_phone" to transaksi.friend_phone,
                "split_amount" to transaksi.split_amount.toString()
            )
        }
        q.add(stringRequest)
    }
    private fun ConfirmDelete()
    {
        AlertDialog.Builder(this).setTitle("Hapus Transaksi")
            .setMessage("\"${transaksi.title}\" akan dihapus permanen.")
            .setPositiveButton("Hapus"){
                    _,_-> deleteTransaction()}
            .setNegativeButton("Batal", null)
            .show()
    }


    private fun deleteTransaction(){
        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/backend/delete_transaction.php"

        val stringRequest = object : StringRequest(Request.Method.POST, url,
            Response.Listener<String> {
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    Toast.makeText(this, "Transaksi dihapus", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Toast.makeText(this, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams() = hashMapOf(
                "id" to transaksi.id.toString(),
                "user_id" to userID.toString()
            )
        }
        q.add(stringRequest)
    }

}
